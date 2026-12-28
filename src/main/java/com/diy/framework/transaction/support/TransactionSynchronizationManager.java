package com.diy.framework.transaction.support;

import java.sql.Connection;

public final class TransactionSynchronizationManager {

	private static final ThreadLocal<Connection> CONNECTION = new ThreadLocal<>();
	private static final ThreadLocal<Boolean> ROLLBACK_ONLY = ThreadLocal.withInitial(() -> false);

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
		ROLLBACK_ONLY.remove();
	}

	public static void setRollbackOnly() {
		ROLLBACK_ONLY.set(true);
	}

	public static boolean isRollbackOnly() {
		return ROLLBACK_ONLY.get();
	}
}
