package com.diy.framework.transaction;

public interface TransactionManager {

    TransactionStatus getTransaction();

    void commit(TransactionStatus status);

    void rollback(TransactionStatus status);
}
