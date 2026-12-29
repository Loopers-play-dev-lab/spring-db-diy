package com.diy.framework.jdbc.datasource;

import com.diy.framework.data.DataSource;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class DataSourceUtils {

    public static Connection getConnection(final DataSource dataSource) throws SQLException {
        final ConnectionHolder holder = (ConnectionHolder) TransactionSynchronizationManager.getResource(dataSource);
        if (holder != null) {
            return holder.getConnection();
        }
        return dataSource.getConnection();
    }

    public static void releaseConnection(final Connection connection, final DataSource dataSource) throws SQLException {
        if (connection == null) {
            return;
        }
        final ConnectionHolder holder = (ConnectionHolder) TransactionSynchronizationManager.getResource(dataSource);
        if (holder != null && holder.getConnection() == connection) {
            return;
        }
        connection.close();
    }
}
