package com.diy.framework.trasaction;

public interface PlatformTransactionManager {
    TransactionStatus getTransactionStatus();

    void commit(TransactionStatus status);

    void rollback(TransactionStatus status);
}
