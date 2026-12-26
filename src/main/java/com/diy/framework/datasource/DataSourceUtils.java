package com.diy.framework.datasource;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.trasaction.support.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

public class DataSourceUtils {

    public static Connection getConnection(final DataSource dataSource) throws SQLException {
        final Connection connection = (Connection) TransactionSynchronizationManager.getResource(dataSource);

        if (connection != null) {
            return connection;
        }

        return dataSource.getConnection();
    }

    /** getConnection으로 얻은 커넥션을 정리한다. 트랜잭션이 소유한 커넥션은 닫지 않는다. */
    public static void releaseConnection(final Connection connection, final DataSource dataSource) throws SQLException {
        if(connection == null || connection == TransactionSynchronizationManager.getResource(dataSource)) {
            return;
        }

        connection.close();
    }

}
