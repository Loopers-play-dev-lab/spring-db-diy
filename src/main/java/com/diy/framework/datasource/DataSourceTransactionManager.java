package com.diy.framework.datasource;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.DataAccessException;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.trasaction.PlatformTransactionManager;
import com.diy.framework.trasaction.TransactionStatus;
import com.diy.framework.trasaction.support.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class DataSourceTransactionManager implements PlatformTransactionManager {
    private final DataSource dataSource;

    public DataSourceTransactionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public TransactionStatus getTransactionStatus() {
        Connection connection = null;
        try {
            connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            TransactionSynchronizationManager.bindResource(dataSource, connection);
            return new TransactionStatus(connection);
        } catch (SQLException e) {
            closeQuietly(connection);
            throw new DataAccessException(e);
        } catch (RuntimeException e) {
            closeQuietly(connection);
            throw e;
        }
    }

    @Override
    public void commit(TransactionStatus status) {
        final Connection connection = (Connection) status.getTransaction();

        try {
            connection.commit();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        } finally {
            cleanUp(connection);
        }
    }

    @Override
    public void rollback(TransactionStatus status) {
        final Connection connection = (Connection) status.getTransaction();

        try {
            connection.rollback();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        } finally {
            cleanUp(connection);
        }
    }

    private void cleanUp(Connection connection) {
        TransactionSynchronizationManager.unbindResource(dataSource);
        try {
            connection.setAutoCommit(true);
            connection.close();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    private static void closeQuietly(Connection connection) {
        if (connection == null) {
            return;
        }
        try {
            connection.close();
        } catch (SQLException ignored) {
            // 원래 예외를 가리지 않기 위해 무시한다
        }
    }
}
