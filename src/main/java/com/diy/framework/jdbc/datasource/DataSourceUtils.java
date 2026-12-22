package com.diy.framework.jdbc.datasource;

import com.diy.framework.dao.DataAccessException;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;
import java.sql.Connection;
import java.sql.SQLException;

public abstract class DataSourceUtils {
    public static Connection getConnection(DataSource dataSource) {
        Connection boundConnection = TransactionSynchronizationManager.getResource(dataSource);
        if (boundConnection != null) {
            return boundConnection;
        }
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to obtain JDBC Connection", e);
        }
    }

    public static void releaseConnection(Connection con, DataSource dataSource) {
        if (con == TransactionSynchronizationManager.getResource(dataSource)) {
            return;
        }
        try {
            con.close();
        } catch (SQLException ignored) {
        }
    }
}
