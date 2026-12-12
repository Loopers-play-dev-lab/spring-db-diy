package com.diy.framework.jdbc.pool;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;

final class PooledConnectionHandler implements InvocationHandler {
    private final Connection physical;
    private final ConnectionRelease connectionRelease;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    private PooledConnectionHandler(Connection physical, ConnectionRelease connectionRelease) {
        this.physical = physical;
        this.connectionRelease = connectionRelease;
    }

    static Connection wrap(Connection physical, ConnectionRelease connectionRelease) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class},
                new PooledConnectionHandler(physical, connectionRelease));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        return switch (method.getName()) {
            case "close" -> {
                if (closed.compareAndSet(false, true)) {
                    connectionRelease.release(physical);
                }
                yield null;
            }
            case "isClosed" -> closed.get();
            case "equals" -> proxy == args[0];
            case "hashCode" -> System.identityHashCode(proxy);
            case "toString" -> "PooledConnection[" + physical + "]";
            default -> forward(method, args);
        };
    }

    private Object forward(Method method, Object[] args) throws Throwable {
        if (closed.get()) {
            throw new SQLException("Connection is closed");
        }
        try {
            return method.invoke(physical, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
