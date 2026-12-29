package com.diy.framework.transaction;

public class UnexpectedRollbackException extends RuntimeException {

    public UnexpectedRollbackException(final String message) {
        super(message);
    }
}
