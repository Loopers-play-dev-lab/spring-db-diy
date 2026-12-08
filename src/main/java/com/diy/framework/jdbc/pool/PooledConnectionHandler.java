package com.diy.framework.jdbc.pool;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

final class PooledConnectionHandler implements InvocationHandler {
    private final Connection physical;
    private final Consumer<Connection> release;
    private final AtomicBoolean closed = new AtomicBoolean(false);

    public PooledConnectionHandler(Connection physical, Consumer<Connection> release) {
        this.physical = physical;
        this.release = release;
    }

    static Connection wrap(Connection physical, Consumer<Connection> release) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] {Connection.class},
                new PooledConnectionHandler(physical, release));
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        return switch (method.getName()) {
            case "close" -> {
                if (closed.compareAndSet(false, true)) {
                    release.accept(physical);
                }
                yield null;
            }
            case "isClosed" -> closed.get();
            case "equals" -> proxy == args[0];
            case "hashCode" -> System.identityHashCode(proxy);
            case "toString" -> "PooledConnection[" + physical + "]";
            case "isWrapperFor" -> ((Class<?>) args[0]).isInstance(physical);
            case "unwrap" -> {
                if (((Class<?>) args[0]).isInstance(physical)) {
                    yield physical;
                }
                throw new SQLException("Not a wrapper for " + args[0]);
            }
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
