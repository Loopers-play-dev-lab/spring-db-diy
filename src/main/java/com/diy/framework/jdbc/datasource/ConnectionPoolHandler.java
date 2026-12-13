package com.diy.framework.jdbc.datasource;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.sql.Connection;
import java.util.concurrent.BlockingQueue;

public class ConnectionPoolHandler implements InvocationHandler {

    private final Connection target;
    private final BlockingQueue<Connection> pool;

    public ConnectionPoolHandler(Connection target, BlockingQueue<Connection> pool) {
        this.target = target;
        this.pool = pool;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        if("close".equals(method.getName())) {
            pool.offer((Connection) proxy);
            return null;
        }

        return method.invoke(target, args);
    }
}
