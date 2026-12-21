package com.diy.framework.jdbc;

public class IncorrectResultSizeException extends RuntimeException {
	private final int expectedSize;
	private final int actualSize;

	public IncorrectResultSizeException(final int expectedSize, final int actualSize) {
		super("결과가 " + expectedSize + "건이어야 하는데 " + actualSize + "건입니다");
		this.expectedSize = expectedSize;
		this.actualSize = actualSize;
	}

	public int getExpectedSize() {
		return expectedSize;
	}

	public int getActualSize() {
		return actualSize;
	}
}
