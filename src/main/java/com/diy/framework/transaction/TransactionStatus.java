package com.diy.framework.transaction;

public class TransactionStatus {

    private final Object transaction;
    private final boolean newTransaction;
    private final Object suspendedResources;

    public TransactionStatus(final Object transaction, final boolean newTransaction) {
        this(transaction, newTransaction, null);
    }

    public TransactionStatus(final Object transaction, final boolean newTransaction, final Object suspendedResources) {
        this.transaction = transaction;
        this.newTransaction = newTransaction;
        this.suspendedResources = suspendedResources;
    }

    public Object getTransaction() {
        return transaction;
    }

    /** 이 트랜잭션을 직접 시작했는지(물리 트랜잭션의 주인인지). */
    public boolean isNewTransaction() {
        return newTransaction;
    }

    /** 새 트랜잭션을 시작하느라 잠시 내려둔 바깥 트랜잭션. 없으면 null. */
    public Object getSuspendedResources() {
        return suspendedResources;
    }
}
