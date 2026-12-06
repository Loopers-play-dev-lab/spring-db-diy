package com.diy.framework.jdbc;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class ConnectionPool implements DataSource {
	private final BlockingQueue<Connection> pool;
	private final long timeoutMillis;

	public ConnectionPool(final DataSource dataSource, final int poolSize, final long timeoutMillis) throws SQLException {
		this.pool = new ArrayBlockingQueue<>(poolSize);
		this.timeoutMillis = timeoutMillis;
		for (int i = 0; i < poolSize; i++) {
			pool.add(dataSource.getConnection());
		}
	}

	@Override
	public Connection getConnection() throws SQLException {
		try{
			final Connection connection = pool.poll(timeoutMillis, TimeUnit.MILLISECONDS);
			if(connection == null){
				throw new SQLException("connection is null");
			}
			return wrap(connection);
		}catch(InterruptedException e){
			Thread.currentThread().interrupt();
			throw new SQLException("connection interrupted",e);
		}
	}

	private Connection wrap(final Connection target){
		final AtomicBoolean closed = new AtomicBoolean(false);
		return (Connection)Proxy.newProxyInstance(
			Connection.class.getClassLoader(),
			new Class<?>[]{Connection.class},
			(proxy, method, args) -> {
				if("close".equals(method.getName())){
					if(closed.compareAndSet(false, true)){
						try{
							if(!target.getAutoCommit()){
								target.rollback();
								target.setAutoCommit(true);
							}
						}finally {
							pool.offer(target);
						}
					}
					return null;
				}

				if("isClosed".equals(method.getName())){
					return closed.get() || target.isClosed();
				}

				if(closed.get()){
					throw new SQLException("connection already closed");
				}
				try{
					return method.invoke(target, args);
				}catch(InvocationTargetException e){
					throw e.getCause();
				}

			}
		);
	}
}
