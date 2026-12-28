package com.diy.framework.data.transaction;

public class TransactionStatus {

    private Object transaction;

    public TransactionStatus(Object transaction) {
        this.transaction = transaction;
    }

    public Object getTransaction() {
        return transaction;
    }
}
