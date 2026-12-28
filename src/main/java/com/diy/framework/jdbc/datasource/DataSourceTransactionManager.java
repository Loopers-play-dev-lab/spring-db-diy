package com.diy.framework.jdbc.datasource;

import java.sql.Connection;
import java.sql.SQLException;

import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionException;
import com.diy.framework.transaction.TransactionStatus;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

public class DataSourceTransactionManager implements PlatformTransactionManager {

	private final DataSource dataSource;

	public DataSourceTransactionManager(final DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@Override
	public TransactionStatus getTransaction() {
		if (TransactionSynchronizationManager.getConnection() != null) {
			return new TransactionStatus(false);
		}

		try {
			final Connection connection = dataSource.getConnection();
			try {
				connection.setAutoCommit(false);
			} catch (SQLException e) {
				connection.close();
				throw e;
			}
			TransactionSynchronizationManager.bindConnection(connection);
			return new TransactionStatus(true);
		} catch (SQLException e) {
			throw new TransactionException(e);
		}
	}

	@Override
	public void commit(final TransactionStatus status) {
		if (status.isCompleted()) {
			throw new TransactionException("이미 완료된 트랜잭션입니다.");
		}
		if (!status.isNewTransaction()) {
			status.setCompleted();
			return;
		}
		if (TransactionSynchronizationManager.isRollbackOnly()) {
			rollback(status);
			throw new TransactionException("참여한 트랜잭션이 롤백을 요청해 전체 트랜잭션을 롤백했습니다.");
		}

		final Connection connection = TransactionSynchronizationManager.getConnection();
		try (connection) {
			try {
				connection.commit();
			} catch (SQLException e) {
				connection.rollback();
				throw e;
			} finally {
				status.setCompleted();
				TransactionSynchronizationManager.unbindConnection();
				connection.setAutoCommit(true);
			}
		} catch (SQLException e) {
			throw new TransactionException(e);
		}
	}

	@Override
	public void rollback(final TransactionStatus status) {
		if (status.isCompleted()) {
			throw new TransactionException("이미 완료된 트랜잭션입니다.");
		}
		if (!status.isNewTransaction()) {
			TransactionSynchronizationManager.setRollbackOnly();
			status.setCompleted();
			return;
		}

		final Connection connection = TransactionSynchronizationManager.getConnection();
		try (connection) {
			try {
				connection.rollback();
			} finally {
				status.setCompleted();
				TransactionSynchronizationManager.unbindConnection();
				connection.setAutoCommit(true);
			}
		} catch (SQLException e) {
			throw new TransactionException(e);
		}
	}
}
