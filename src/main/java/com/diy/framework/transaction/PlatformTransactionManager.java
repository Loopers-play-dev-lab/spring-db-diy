package com.diy.framework.transaction;

import com.diy.framework.transaction.annotation.Propagation;

public interface PlatformTransactionManager {

    default TransactionStatus getTransaction() {
        return getTransaction(Propagation.REQUIRED);
    }

    TransactionStatus getTransaction(Propagation propagation);

    void commit(TransactionStatus status);

    void rollback(TransactionStatus status);
}
