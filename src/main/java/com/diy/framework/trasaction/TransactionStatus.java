package com.diy.framework.trasaction;

public class TransactionStatus {
    private final Object transaction;

    public TransactionStatus(Object transaction) {
        this.transaction = transaction;
    }

    public Object getTransaction() {
        return transaction;
    }
}
