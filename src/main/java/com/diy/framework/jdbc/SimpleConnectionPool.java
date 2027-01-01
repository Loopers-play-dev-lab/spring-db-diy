package com.diy.framework.jdbc;

import com.mysql.cj.jdbc.ConnectionImpl;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class SimpleConnectionPool implements DataSource{
    private final BlockingQueue<Connection> pool;
    private final Duration timeout;

    // 애플리케이션 시작 시 미리 생성
    public SimpleConnectionPool(final DataSource delegate, final int poolSize, final Duration timeout) throws SQLException {
        this.pool = new ArrayBlockingQueue<>(poolSize);
        this.timeout = timeout;
        for (int i = 0; i < poolSize; i++) {
            pool.add(delegate.getConnection());
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        final Connection connection;
        try {
            connection = pool.poll(timeout.toMillis(), TimeUnit.MILLISECONDS);

            if (connection == null) {
                throw new SQLException("커넥션을 빌리지 못했습니다. 대기 시간 = " + timeout.toMillis() + "ms");
            }

            return lend(connection);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("커넥션을 기다리는 중에 인터럽트가 걸렸습니다.", e);
        }
    }

    // close()만 가로채 풀에 돌려놓고, 나머지 호출은 원본에 그대로 위임한다.
    private Connection lend(final Connection target) {
        final AtomicBoolean returned = new AtomicBoolean();

        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("close")) {
                        if (returned.compareAndSet(false, true)) {
                            pool.add(target);
                        }
                        return null;
                    }

                    try {
                        return method.invoke(target, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }
}
