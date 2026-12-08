package com.diy.framework.jdbc.datasource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class DiyConnectionPool implements DataSource {

	private final BlockingQueue<Connection> connections;
	private final long timeoutMillis;

	public DiyConnectionPool(final DataSource dataSource, final int poolSize, final long timeoutMillis) throws
		SQLException {
		this.connections = new ArrayBlockingQueue<>(poolSize);
		this.timeoutMillis = timeoutMillis;

		for (int i = 0; i < poolSize; i++) {
			connections.add(dataSource.getConnection());
		}
	}

	@Override
	public Connection getConnection() throws SQLException {
		try {
			final Connection connection = connections.poll(timeoutMillis, TimeUnit.MILLISECONDS);
			if (connection == null) {
				throw new SQLTransientConnectionException("사용 가능한 커넥션이 없습니다.");
			}
			return new DiyConnection(connection, this);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new SQLException("커넥션을 기다리는 중 인터럽트가 발생했습니다.", e);
		}
	}

	void release(final Connection connection) {
		connections.offer(connection);
	}
}
