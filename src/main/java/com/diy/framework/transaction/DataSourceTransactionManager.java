package com.diy.framework.transaction;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DataSourceTransactionManager implements TransactionManager {

    private final DataSource dataSource;

    public DataSourceTransactionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void begin() {
        try {
            Connection connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            ConnectionHolder.bind(connection);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

    }

    @Override
    public void commit() {
        Connection connection = ConnectionHolder.get();
        try {
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            release(connection);
        }
    }

    @Override
    public void rollback() {
        Connection connection = ConnectionHolder.get();
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            release(connection);
        }
    }

    private static void release(Connection connection) {
        ConnectionHolder.unbind();
        try {
            connection.setAutoCommit(true);
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}