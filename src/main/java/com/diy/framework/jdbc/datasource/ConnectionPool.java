package com.diy.framework.jdbc.datasource;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ConnectionPool implements DataSource{

    private final DataSource dataSource;
    private final BlockingQueue<Connection> pool;
    private final long timeoutSeconds;

    public ConnectionPool(DataSource dataSource, int poolSize, long timeoutSeconds) throws SQLException {
        this.dataSource = dataSource;
        this.pool = new ArrayBlockingQueue<>(poolSize);
        this.timeoutSeconds = timeoutSeconds;

        for (int i = 0; i < poolSize; i++) {
            pool.offer(dataSource.getConnection());
        }
        System.out.println("커넥션 풀 초기화 완료 (크기: " + poolSize + ")");

    }

    // 커넥션 대여
    @Override
    public Connection getConnection() throws SQLException {
        Connection conn;

        try {
            conn = pool.poll(timeoutSeconds, TimeUnit.SECONDS);

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("커넥션 대기 중 인터럽트 발생", e);
        }

        if (conn == null) {
            throw new SQLException("커넥션 대여시간 초과");
        }

        if (conn.isClosed() || !conn.isValid(1)) {
            closeActualConnection(conn);
            conn = dataSource.getConnection();
        }
        return wrap(conn);
    }

    // close()만 가로채서 풀에 반납, 나머지는 그대로 진짜 커넥션에 넘기기
    private Connection wrap(final Connection real) {
        final AtomicBoolean closed = new AtomicBoolean(false);
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("close")) {
                        if (closed.compareAndSet(false, true)) {
                            releaseConnection(real);
                        }
                        return null;
                    }
                    try {
                        return method.invoke(real, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    // 커넥션 반납
    private void releaseConnection(Connection conn) {
        if (!pool.offer(conn)) {
            closeActualConnection(conn);
        }
    }

    // 애플리케이션 종료 시 모든 커넥션 정리
    public void shutdown() {
        for (Connection conn : pool) {
            closeActualConnection(conn);
        }
        pool.clear();
        System.out.println("커넥션 풀 종료 완료");
    }

    private void closeActualConnection(Connection conn) {
        try {
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }


}
