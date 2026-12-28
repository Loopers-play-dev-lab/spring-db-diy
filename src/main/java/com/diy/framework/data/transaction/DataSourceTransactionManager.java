package com.diy.framework.data.transaction;

import com.diy.framework.data.DataSource;
import com.diy.framework.data.DataSourceUtils;

import java.sql.Connection;

/**
 * 트랜잭션 매니저
 * 트랜잭션 시작, 커밋, 롤백 및 자원 정리
 */
public class DataSourceTransactionManager implements PlatformTransactionManager {

    private final DataSource dataSource;

    public DataSourceTransactionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public TransactionStatus getTransaction() {
        try {
            final Connection connection = DataSourceUtils.getConnection(dataSource);
            connection.setAutoCommit(false);
            TransactionSynchronizationManager.bindResource(dataSource, connection);
            return new TransactionStatus(connection);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void commit(TransactionStatus status) {
        final Connection connection = (Connection) status.getTransaction();
        try {
            if (connection == null) {
                throw new IllegalStateException("No connection found for DataSource");
            }
            connection.commit();
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            cleanup(connection);
        }
    }

    @Override
    public void rollback(TransactionStatus status) {
        final Connection connection = (Connection) status.getTransaction();
        try {
            if (connection == null) {
                throw new IllegalStateException("No connection found for DataSource");
            }
            connection.rollback();
            cleanup(connection);
        } catch (Exception e) {
            throw new RuntimeException(e);
        } finally {
            cleanup(connection);
        }
    }

    private void cleanup(final Connection connection) {
        TransactionSynchronizationManager.unbindResource(dataSource);
        try {
            if (connection != null) {
                connection.setAutoCommit(true);
                connection.close();
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
