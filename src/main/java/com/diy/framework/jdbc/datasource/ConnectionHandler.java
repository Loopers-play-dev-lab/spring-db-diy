package com.diy.framework.jdbc.datasource;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.sql.Connection;

public class ConnectionHandler implements InvocationHandler {

    private final Connection target;
    private final ConnectionPool connectionPool;

    public ConnectionHandler(Connection target, ConnectionPool connectionPool) {
        this.target = target;
        this.connectionPool = connectionPool;
    }

    @Override
    public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) throws Throwable {
        if (method.getName().equals("close")) {
            connectionPool.releaseConnection(target);
            return null;
        }

        try {
            return method.invoke(target, args);
        } catch (InvocationTargetException e) {
            throw e.getCause();
        }
    }
}
