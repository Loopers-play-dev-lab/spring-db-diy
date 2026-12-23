package com.diy.framework.jdbc.transaction;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.template.ConnectionHolder;

import java.sql.Connection;
import java.sql.SQLException;

public class JdbcTransactionManager implements TransactionManager {

    private final DataSource dataSource;

    public JdbcTransactionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void begin() throws SQLException {
        Connection connection = dataSource.getConnection();
        connection.setAutoCommit(false);
        ConnectionHolder.setConnection(connection);
    }

    @Override
    public void commit() throws SQLException {
        Connection connection = ConnectionHolder.getConnection();
        connection.commit();
    }

    @Override
    public void rollback() throws SQLException {
        Connection connection = ConnectionHolder.getConnection();
        connection.rollback();
    }

    @Override
    public void close() throws SQLException {
        Connection connection = ConnectionHolder.getConnection();
        connection.setAutoCommit(true);
        connection.close();
        ConnectionHolder.clearConnection();
    }
}
