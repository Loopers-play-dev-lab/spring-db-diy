package com.diy.framework.transaction;

import java.sql.Connection;
import java.sql.SQLException;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.TransactionSynchronizationManager;

public class DataSourceTransactionManager implements PlatformTransactionManager{
	private final DataSource dataSource;

	public DataSourceTransactionManager(final DataSource dataSource) {
		this.dataSource = dataSource;
	}

	@Override
	public TransactionStatus getTransaction(TransactionDefinition definition){
		Connection conn = null;
		try{
			conn = dataSource.getConnection();
			conn.setAutoCommit(false);
			TransactionSynchronizationManager.bindResource(dataSource,conn);
			return new TransactionStatus(conn);
		}catch (SQLException e) {
			if (conn != null) {
				try {
					conn.close();
				} catch (SQLException e1) {
				}
			}
			throw new IllegalStateException("트랜잭션 시작 실패", e);
		}
	}

	@Override
	public void commit(TransactionStatus status){
		Connection conn = status.getConnection();
		try{
			conn.commit();
		}catch (SQLException e){
			throw new IllegalStateException("커밋 실패",e);
		}finally {
			release(conn);
		}

	}

	@Override
	public void rollback(TransactionStatus status){
		Connection conn = status.getConnection();
		try{
			conn.rollback();
		}catch (SQLException e){
			throw new IllegalStateException("롤백 실패",e);
		}finally {
			release(conn);
		}
	}

	private void release(Connection conn){
		TransactionSynchronizationManager.unbindResource(dataSource);
		try{
			conn.close();
		}catch (SQLException e){
			e.printStackTrace();
		}
	}
}
