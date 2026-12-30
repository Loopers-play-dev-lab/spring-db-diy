package com.diy.framework.jdbc.datasource;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.DataSource;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;
import com.diy.framework.transaction.UnexpectedRollbackException;
import com.diy.framework.transaction.annotation.Propagation;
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
    public TransactionStatus getTransaction(final Propagation propagation) {
        final ConnectionHolder existing = (ConnectionHolder) TransactionSynchronizationManager.getResource(dataSource);
        if (existing == null) {
            return startTransaction(null);
        }

        if (propagation == Propagation.REQUIRES_NEW) {
            final Object suspended = TransactionSynchronizationManager.unbindResource(dataSource);
            try {
                return startTransaction(suspended);
            } catch (RuntimeException e) {
                TransactionSynchronizationManager.bindResource(dataSource, suspended);
                throw e;
            }
        }

        return new TransactionStatus(existing, false);
    }

    private TransactionStatus startTransaction(final Object suspended) {
        try {
            final Connection connection = dataSource.getConnection();
            connection.setAutoCommit(false);
            final ConnectionHolder holder = new ConnectionHolder(connection);
            TransactionSynchronizationManager.bindResource(dataSource, holder);
            return new TransactionStatus(holder, true, suspended);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    /*
    @Transactional fun foo() { bar(); call(); }
    @Transactional(REQUIRES_NEW) fun bar() { }
    @Transactional(REQUIRED) fun call() { }

    1. foo() -> connection bind
    2. bar() -> REQUIRES_NEW -> new Connection bind, foo Connection unbind
    3. bar() commit/rollback -> bar Connection unbind, foo Connection bind
    4. call() -> REQUIRED -> foo Connection 을 사용
    */

    @Override
    public void commit(final TransactionStatus status) {
        if (!status.isNewTransaction()) {
            return;
        }

        final ConnectionHolder holder = (ConnectionHolder) status.getTransaction();
        if (holder.isRollbackOnly()) {
            rollback(status);
            throw new UnexpectedRollbackException("참여한 트랜잭션에서 롤백이 표시되어 전체 트랜잭션을 롤백했습니다.");
        }

        try {
            holder.getConnection().commit();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            cleanup(status);
        }
    }

    @Override
    public void rollback(final TransactionStatus status) {
        final ConnectionHolder holder = (ConnectionHolder) status.getTransaction();
        if (!status.isNewTransaction()) {
            holder.setRollbackOnly();
            return;
        }

        try {
            holder.getConnection().rollback();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            cleanup(status);
        }
    }

    private void cleanup(final TransactionStatus status) {
        final Connection connection = ((ConnectionHolder) status.getTransaction()).getConnection();
        TransactionSynchronizationManager.unbindResource(dataSource);
        try {
            connection.setAutoCommit(true);
            connection.close();
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (status.getSuspendedResources() != null) {
                TransactionSynchronizationManager.bindResource(dataSource, status.getSuspendedResources());
            }
        }
    }
}
