package com.diy.framework.data.transaction;

public interface PlatformTransactionManager {

    TransactionStatus getTransaction();

    void commit(TransactionStatus status);

    void rollback(TransactionStatus status);
}
