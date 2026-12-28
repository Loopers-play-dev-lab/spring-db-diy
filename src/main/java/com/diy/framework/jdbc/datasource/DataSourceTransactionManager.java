package com.diy.framework.jdbc.datasource;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.DataSource;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DataSourceTransactionManager implements PlatformTransactionManager {

    private final DataSource dataSource;

    public DataSourceTransactionManager(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public TransactionStatus getTransaction() {
        try {
            final Connection connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            TransactionSynchronizationManager.bindResource(dataSource, connection);
            return new TransactionStatus(connection);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void commit(final TransactionStatus status) {
        final Connection connection = (Connection) status.getTransaction();
        try {
            connection.commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            cleanup(connection);
        }
    }

    @Override
    public void rollback(final TransactionStatus status) {
        final Connection connection = (Connection) status.getTransaction();
        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            cleanup(connection);
        }
    }

    private void cleanup(final Connection connection) {
        TransactionSynchronizationManager.unbindResource(dataSource);
        try {
            connection.setAutoCommit(true);
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}
