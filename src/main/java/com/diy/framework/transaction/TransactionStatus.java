package com.diy.framework.transaction;

public class TransactionStatus {

    private final Object transaction;

    public TransactionStatus(final Object transaction) {
        this.transaction = transaction;
    }

    public Object getTransaction() {
        return transaction;
    }
}
