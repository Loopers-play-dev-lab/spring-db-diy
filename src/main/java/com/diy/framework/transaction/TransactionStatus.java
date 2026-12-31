package com.diy.framework.transaction;

import java.sql.Connection;

public class TransactionStatus {
	private final Connection connection;

	public TransactionStatus(final Connection connection) {
		this.connection = connection;
	}

	public Connection getConnection() {
		return this.connection;
	}
}
