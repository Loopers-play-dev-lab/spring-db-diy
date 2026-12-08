package com.diy.app.datasource;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class PooledDataSource implements DataSource {

    private final BlockingQueue<Connection> idle;
    private final long timeoutMillis;

    public PooledDataSource(final DataSource target, final int size, final long timeoutMillis) throws SQLException {
        this.idle = new ArrayBlockingQueue<>(size);
        this.timeoutMillis = timeoutMillis;

        for (int i = 0; i < size; i++) {
            idle.add(target.getConnection());
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        return wrap(borrow());
    }

    private Connection borrow() throws SQLException {
        try {
            final Connection connection = idle.poll(timeoutMillis, TimeUnit.MILLISECONDS);
            if (connection == null) {
                throw new SQLException("사용할 수 있는 커넥션이 없습니다. 대기 시간(ms)=" + timeoutMillis);
            }
            return connection;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("커넥션을 기다리다 중단되었습니다.", e);
        }
    }

    private void release(final Connection connection) throws SQLException {
        if (!connection.getAutoCommit()) {
            connection.rollback();
            connection.setAutoCommit(true);
        }
        idle.add(connection);
    }

    private Connection wrap(final Connection connection) {
        final AtomicBoolean returned = new AtomicBoolean();

        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if (method.getDeclaringClass() == Object.class) {
                        return invokeObjectMethod(proxy, method, args, connection);
                    }
                    if (method.getName().equals("close")) {
                        if (returned.compareAndSet(false, true)) {
                            release(connection);
                        }
                        return null;
                    }
                    if (method.getName().equals("isClosed")) {
                        return returned.get() || connection.isClosed();
                    }
                    if (returned.get()) {
                        throw new SQLException("이미 반납한 커넥션입니다.");
                    }
                    try {
                        return method.invoke(connection, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    private Object invokeObjectMethod(final Object proxy, final Method method, final Object[] args,
                                      final Connection connection) {
        return switch (method.getName()) {
            case "equals" -> proxy == args[0];
            case "hashCode" -> System.identityHashCode(proxy);
            default -> "Pooled[" + connection + "]";
        };
    }
}
