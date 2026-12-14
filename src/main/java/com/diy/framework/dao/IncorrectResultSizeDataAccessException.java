package com.diy.framework.dao;

public class IncorrectResultSizeDataAccessException extends DataAccessException {

	public IncorrectResultSizeDataAccessException(final int expectedSize, final int actualSize) {
		super("조회 결과의 행 수가 맞지 않습니다. expected=" + expectedSize + ", actual=" + actualSize);
	}
}
