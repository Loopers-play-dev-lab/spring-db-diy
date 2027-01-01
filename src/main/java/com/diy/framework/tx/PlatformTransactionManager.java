package com.diy.framework.tx;

import com.diy.framework.tx.annotation.Propagation;

/**
 * 트랜잭션 시작, 커밋, 롤백을 추상화
 */
public interface PlatformTransactionManager {

    default TransactionStatus getTransaction() {
        return getTransaction(Propagation.REQUIRED);
    }

    TransactionStatus getTransaction(Propagation propagation);

    void commit(TransactionStatus status);

    void rollback(TransactionStatus status);
}
