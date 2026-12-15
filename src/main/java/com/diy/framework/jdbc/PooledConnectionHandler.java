package com.diy.framework.jdbc;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;

class PooledConnectionHandler implements InvocationHandler {

    private final Connection target;
    private final ConnectionPool pool;
    private final AtomicBoolean returned = new AtomicBoolean(false);

    PooledConnectionHandler(final Connection target, final ConnectionPool pool) {
        this.target = target;
        this.pool = pool;
    }

    @Override
    public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {
        final String name = method.getName();

        if (name.equals("close")) {
            if (returned.compareAndSet(false, true)) {
                pool.release(target);
            }
            return null;
        }

        if (name.equals("isClosed") && returned.get()) {
            return true;
        }

        if (name.equals("equals")) {
            return proxy == args[0];
        }

        if (name.equals("hashCode")) {
            return System.identityHashCode(proxy);
        }

        if (name.equals("toString")) {
            return "PooledConnection[" + target + "]";
        }

        if (returned.get()) {
            throw new SQLException("connection already returned");
        }

        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
