package com.diy.framework.jdbc;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.TransactionException;
import com.diy.framework.transaction.TransactionManager;
import com.diy.framework.transaction.TransactionStatus;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class JdbcTransactionManager implements TransactionManager {

    private final DataSource dataSource;
    private final JdbcConnectionHolder connectionHolder;

    public JdbcTransactionManager(DataSource dataSource, JdbcConnectionHolder connectionHolder) {
        this.dataSource = dataSource;
        this.connectionHolder = connectionHolder;
    }

    @Override
    public TransactionStatus getTransaction() {
        if (connectionHolder.getConnection() != null) {
            throw new IllegalStateException("현재 스레드에서 트랜잭션이 이미 진행 중입니다.");
        }

        final Connection connection;
        try {
            connection = dataSource.getConnection();
        } catch (SQLException e) {
            throw new TransactionException("트랜잭션 커넥션을 가져오지 못했습니다.", e);
        }

        try {
            connection.setAutoCommit(false);
            connectionHolder.bind(connection);
            return new JdbcTransactionStatus(connection);
        } catch (SQLException | RuntimeException e) {
            if (connectionHolder.getConnection() == connection) {
                connectionHolder.unbind();
            }
            cleanupAfterBeginFailure(connection, e);
            if (e instanceof SQLException sqlException) {
                throw new TransactionException("트랜잭션을 시작하지 못했습니다.", sqlException);
            }
            throw (RuntimeException) e;
        }
    }

    @Override
    public void commit(TransactionStatus status) {
        JdbcTransactionStatus jdbcStatus = requireStatus(status);
        if (jdbcStatus.completed) {
            throw new IllegalStateException("이미 완료된 트랜잭션입니다.");
        }
        requireBoundToCurrentThread(jdbcStatus);

        try {
            jdbcStatus.connection.commit();
        } catch (SQLException e) {
            throw new TransactionException("트랜잭션 커밋에 실패했습니다.", e);
        }

        jdbcStatus.completed = true;
        release(jdbcStatus.connection);
    }

    @Override
    public void rollback(TransactionStatus status) {
        JdbcTransactionStatus jdbcStatus = requireStatus(status);
        if (jdbcStatus.completed) {
            return;
        }
        requireBoundToCurrentThread(jdbcStatus);

        try {
            jdbcStatus.connection.rollback();
        } catch (SQLException rollbackException) {
            jdbcStatus.completed = true;
            connectionHolder.unbind();
            TransactionException failure = new TransactionException(
                    "트랜잭션 롤백에 실패해 커넥션을 폐기합니다.", rollbackException);
            discard(jdbcStatus.connection, failure);
            throw failure;
        }

        jdbcStatus.completed = true;
        release(jdbcStatus.connection);
    }

    private JdbcTransactionStatus requireStatus(TransactionStatus status) {
        if (!(status instanceof JdbcTransactionStatus jdbcStatus)) {
            throw new IllegalArgumentException("이 매니저가 만든 트랜잭션 상태가 아닙니다.");
        }
        return jdbcStatus;
    }

    private void requireBoundToCurrentThread(JdbcTransactionStatus status) {
        if (connectionHolder.getConnection() != status.connection) {
            throw new IllegalStateException("현재 스레드에서 시작한 트랜잭션이 아닙니다.");
        }
    }

    private void release(Connection connection) {
        connectionHolder.unbind();
        try {
            connection.setAutoCommit(true);
        } catch (SQLException resetException) {
            TransactionException failure = new TransactionException(
                    "커넥션 설정 복구에 실패해 커넥션을 폐기합니다.", resetException);
            discard(connection, failure);
            throw failure;
        }

        try {
            connection.close();
        } catch (SQLException closeException) {
            TransactionException failure = new TransactionException(
                    "트랜잭션 커넥션 반환에 실패했습니다.", closeException);
            discard(connection, failure);
            throw failure;
        }
    }

    private void cleanupAfterBeginFailure(Connection connection, Throwable originalException) {
        try {
            connection.setAutoCommit(true);
        } catch (SQLException resetException) {
            originalException.addSuppressed(resetException);
            discard(connection, originalException);
            return;
        }
        try {
            connection.close();
        } catch (SQLException closeException) {
            originalException.addSuppressed(closeException);
            discard(connection, originalException);
        }
    }

    private void discard(Connection connection, Throwable originalException) {
        try {
            dataSource.discardConnection(connection);
        } catch (SQLException discardException) {
            originalException.addSuppressed(discardException);
        }
    }

    private static final class JdbcTransactionStatus implements TransactionStatus {
        private final Connection connection;
        private boolean completed;

        private JdbcTransactionStatus(Connection connection) {
            this.connection = connection;
        }
    }
}
