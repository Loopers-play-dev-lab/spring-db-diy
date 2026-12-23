package com.diy.framework.jdbc;

public class IncorrectResultSizeDataAccessException extends DataAccessException {

    private final int actualSize;

    public IncorrectResultSizeDataAccessException(final int actualSize) {
        super("expected 1 row but found " + actualSize);
        this.actualSize = actualSize;
    }

    public int getActualSize() {
        return actualSize;
    }
}
