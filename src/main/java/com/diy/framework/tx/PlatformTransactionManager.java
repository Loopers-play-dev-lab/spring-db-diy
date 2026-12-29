package com.diy.framework.tx;

/**
 * 트랜잭션 시작, 커밋, 롤백을 추상화
 */
public interface PlatformTransactionManager {

    TransactionStatus getTransaction();

    void commit(TransactionStatus status);

    void rollback(TransactionStatus status);
}
