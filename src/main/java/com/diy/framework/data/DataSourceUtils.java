package com.diy.framework.data;

import com.diy.framework.data.transaction.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

public class DataSourceUtils {

    /**
     * 트랜잭션 동기화 매니저에 보관된 커넥션을 반환한다.
     * 없으면 DataSource에서 새 커넥션을 가져온다.
     * @param dataSource
     * @return
     */
    public static Connection getConnection(final DataSource dataSource) throws SQLException {
        if (dataSource == null) {
            throw new IllegalArgumentException("DataSource must not be null");
        }
        Connection resource = TransactionSynchronizationManager.getResource(dataSource);
        if (resource != null) {
            return resource;
        }
        return dataSource.getConnection();
    }

    public static void releaseConnection(final Connection connection, final DataSource dataSource) throws SQLException {
        if (connection == null || dataSource == null) {
            return;
        }
        Connection resource = TransactionSynchronizationManager.getResource(dataSource);
        if (resource == connection) {
            return;
        }
        connection.close();
    }
}
