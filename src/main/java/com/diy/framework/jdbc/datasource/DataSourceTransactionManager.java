package com.diy.framework.jdbc.datasource;

import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.tx.PlatformTransactionManager;
import com.diy.framework.tx.TransactionStatus;
import com.diy.framework.tx.UnexpectedRollbackException;
import com.diy.framework.tx.support.TransactionSynchronizationManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.SQLException;

@Slf4j
@RequiredArgsConstructor
public class DataSourceTransactionManager implements PlatformTransactionManager {

    private final DataSource dataSource;

    @Override
    public TransactionStatus getTransaction() {
        final ConnectionHolder existing = (ConnectionHolder) TransactionSynchronizationManager.getResource(dataSource);
        if (existing != null) {
            return new DataSourceTransactionStatus(existing, false); // 참여
        }

        return begin(); // 새로 시작
    }

    @Override
    public void commit(TransactionStatus status) {
        final DataSourceTransactionStatus txStatus = toActiveStatus(status);

        if (!txStatus.isNewTransaction()) { // 참여한 쪽은 실제로 커밋하지 않음
            txStatus.markCompleted();
            return;
        }

        if (txStatus.getHolder().isRollbackOnly()) { // 참여한 쪽이 실패함
            rollback(txStatus);
            throw new UnexpectedRollbackException("참여한 트랜잭션이 실패하여 전체를 롤백했습니다.");
        }
        
        try {
            txStatus.getHolder().getConnection().commit();
        } catch (SQLException e) {
            throw new DataAccessException("트랜잭션을 커밋하지 못했습니다.", e);
        } finally {
            cleanup(txStatus);
        }
    }

    @Override
    public void rollback(TransactionStatus status) {
        final DataSourceTransactionStatus txStatus = toActiveStatus(status);

        if (!txStatus.isNewTransaction()) { // 참여한 쪽은 표시만 함
            txStatus.getHolder().markRollbackOnly();
            txStatus.markCompleted();
            return;
        }

        try {
            txStatus.getHolder().getConnection().rollback();
        } catch (SQLException e) {
            throw new DataAccessException("트랜잭션을 롤백하지 못했습니다.", e);
        } finally {
            cleanup(txStatus);
        }
    }

    private TransactionStatus begin() {
        final Connection con = obtainConnection();

        try {
            con.setAutoCommit(false);
            final ConnectionHolder holder = new ConnectionHolder(con);
            TransactionSynchronizationManager.bindResource(dataSource, holder);
            return new DataSourceTransactionStatus(holder, true);
        } catch (SQLException e) {
            closeConnection(con);
            throw new DataAccessException("트랜잭션을 시작하지 못했습니다.", e);
        } catch (RuntimeException e) {
            closeConnection(con);
            throw e;
        }
    }

    private DataSourceTransactionStatus toActiveStatus(TransactionStatus status) {
        if (!(status instanceof DataSourceTransactionStatus txStatus)) {
            throw new IllegalArgumentException("DataSourceTransactionManager가 시작한 트랜잭션이 아닙니다.");
        }

        if (txStatus.isCompleted()) {
            throw new IllegalStateException("이미 커밋 또는 롤백 된 트랜잭션입니다.");
        }

        return txStatus;
    }

    private void cleanup(DataSourceTransactionStatus txStatus) {
        txStatus.markCompleted();
        TransactionSynchronizationManager.unbindResource(dataSource);
        closeConnection(txStatus.getHolder().getConnection());

    }

    private Connection obtainConnection() {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("커넥션을 얻지 못했습니다.", e);
        }
    }

    private void closeConnection(Connection con) {
        try {
            con.close();
        } catch (SQLException e) {
            log.error("커넥션 반납 중 오류가 발생했습니다.", e);
        }
    }

}
