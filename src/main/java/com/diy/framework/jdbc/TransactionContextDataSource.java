package com.diy.framework.jdbc;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;

/** 트랜잭션이 있으면 holder의 커넥션을, 없으면 대상 DataSource의 커넥션을 제공한다. */
public class TransactionContextDataSource implements DataSource {

    private final DataSource targetDataSource;
    private final JdbcConnectionHolder connectionHolder;

    public TransactionContextDataSource(DataSource targetDataSource, JdbcConnectionHolder connectionHolder) {
        this.targetDataSource = targetDataSource;
        this.connectionHolder = connectionHolder;
    }

    @Override
    public Connection getConnection() throws SQLException {
        Connection transactionConnection = connectionHolder.getConnection();
        if (transactionConnection == null) {
            return targetDataSource.getConnection();
        }
        return transactionConnectionProxy(transactionConnection);
    }

    @Override
    public void discardConnection(Connection connection) throws SQLException {
        targetDataSource.discardConnection(connection);
    }

    private Connection transactionConnectionProxy(Connection transactionConnection) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("close") && method.getParameterCount() == 0) {
                        return null;
                    }
                    if (method.getName().equals("isClosed") && method.getParameterCount() == 0) {
                        return connectionHolder.getConnection() != transactionConnection
                                || transactionConnection.isClosed();
                    }
                    if (connectionHolder.getConnection() != transactionConnection) {
                        throw new SQLException("트랜잭션이 끝난 커넥션입니다.");
                    }
                    try {
                        return method.invoke(transactionConnection, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                }
        );
    }
}
