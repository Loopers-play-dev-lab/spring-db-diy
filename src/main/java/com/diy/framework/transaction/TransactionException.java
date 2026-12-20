package com.diy.framework.transaction;

public class TransactionException extends RuntimeException {

	public TransactionException(final String message) {
		super(message);
	}

	public TransactionException(final Throwable cause) {
		super(cause);
	}
}
