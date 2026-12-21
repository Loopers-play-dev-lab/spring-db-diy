package com.diy.framework.transaction;

public class TransactionStatus {

	private final boolean newTransaction;
	private boolean completed;

	public TransactionStatus(final boolean newTransaction) {
		this.newTransaction = newTransaction;
	}

	public boolean isNewTransaction() {
		return newTransaction;
	}

	public boolean isCompleted() {
		return completed;
	}

	public void setCompleted() {
		this.completed = true;
	}
}
