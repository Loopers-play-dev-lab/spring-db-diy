package com.diy.framework.transaction.support;

import java.sql.Connection;

public final class TransactionSynchronizationManager {

	private static final ThreadLocal<Connection> CONNECTION = new ThreadLocal<>();

	private TransactionSynchronizationManager() {
	}

	public static void bindConnection(final Connection connection) {
		CONNECTION.set(connection);
	}

	public static Connection getConnection() {
		return CONNECTION.get();
	}

	public static void unbindConnection() {
		CONNECTION.remove();
	}
}
