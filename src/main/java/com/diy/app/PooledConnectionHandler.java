package com.diy.app;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.util.concurrent.BlockingQueue;

public class PooledConnectionHandler implements InvocationHandler {

    private final Connection target;
    private final BlockingQueue<Connection> pool;

    public PooledConnectionHandler(final Connection target, final BlockingQueue<Connection> pool) {
        this.target = target;
        this.pool = pool;
    }

    @Override
    public Object invoke(final Object proxy, final Method method, final Object[] args) throws Throwable {
        if ("close".equals(method.getName())) {
            pool.offer(target);
            return null;
        }
        return method.invoke(target, args);
    }
}
