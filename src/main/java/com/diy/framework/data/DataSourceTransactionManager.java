package com.diy.framework.data;

import java.sql.Connection;

/**
 * 트랜잭션 매니저
 * 트랜잭션 시작, 커밋, 롤백 및 자원 정리
 */
public class DataSourceTransactionManager {

    public void begin(final DataSource dataSource) {
        try {
            final Connection connection = DataSourceUtils.getConnection(dataSource);
            connection.setAutoCommit(false);
            TransactionSynchronizationManager.bindResource(dataSource, connection);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void commit(final DataSource dataSource) {
        try {
            final Connection connection = TransactionSynchronizationManager.getResource(dataSource);
            if (connection == null) {
                throw new IllegalStateException("No connection found for DataSource");
            }
            connection.commit();
            cleanup(dataSource, connection);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public void rollback(final DataSource dataSource) {
        try {
            final Connection connection = TransactionSynchronizationManager.getResource(dataSource);
            if (connection == null) {
                throw new IllegalStateException("No connection found for DataSource");
            }
            connection.rollback();
            cleanup(dataSource, connection);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private void cleanup(final DataSource dataSource, final Connection connection) {
        try {
            if (connection != null) {
                connection.setAutoCommit(true);
                connection.close();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            TransactionSynchronizationManager.unbindResource(dataSource);
        }
    }
}
