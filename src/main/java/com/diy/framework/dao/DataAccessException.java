package com.diy.framework.dao;

public class DataAccessException extends RuntimeException {

	public DataAccessException(final String message) {
		super(message);
	}

	public DataAccessException(final Throwable cause) {
		super(cause);
	}
}
