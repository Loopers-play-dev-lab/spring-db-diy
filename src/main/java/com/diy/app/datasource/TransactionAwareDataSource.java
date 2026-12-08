package com.diy.app.datasource;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;

public class TransactionAwareDataSource implements DataSource {

    private final DataSource target;
    private final ThreadLocal<Connection> boundConnection = new ThreadLocal<>();

    public TransactionAwareDataSource(final DataSource target) {
        this.target = target;
    }

    @Override
    public Connection getConnection() throws SQLException {
        final Connection bound = boundConnection.get();
        return bound == null ? target.getConnection() : ignoreClose(bound);
    }

    public boolean isBound() {
        return boundConnection.get() != null;
    }

    public Connection bind() throws SQLException {
        final Connection connection = target.getConnection();
        boundConnection.set(connection);
        return connection;
    }

    public void unbind() {
        boundConnection.remove();
    }

    private Connection ignoreClose(final Connection connection) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("close")) {
                        return null;
                    }
                    try {
                        return method.invoke(connection, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }
}
