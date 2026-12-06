package com.diy.app.datasource;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class PooledDataSource implements DataSource {

    private final BlockingQueue<Connection> pool;
    private final long connectionTimeoutMs;

    public PooledDataSource(
            String url,
            String username,
            String password,
            int poolSize,
            long connectionTimeoutMs
    ) throws SQLException {
        this.pool = new ArrayBlockingQueue<>(poolSize);
        this.connectionTimeoutMs = connectionTimeoutMs;

        for (int i = 0; i < poolSize; i++) {
            pool.add(DriverManager.getConnection(url, username, password));
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        final Connection physicalConnection;
        try {
            physicalConnection = pool.poll(connectionTimeoutMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("커넥션 대기가 중단되었습니다.", e);
        }

        if (physicalConnection == null) {
            throw new SQLException("커넥션 풀 대기 시간이 초과되었습니다.");
        }

        AtomicBoolean returned = new AtomicBoolean(false);
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("close") && method.getParameterCount() == 0) {
                        if (returned.compareAndSet(false, true)) {
                            pool.offer(physicalConnection);
                        }
                        return null;
                    }

                    try {
                        return method.invoke(physicalConnection, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }
}
