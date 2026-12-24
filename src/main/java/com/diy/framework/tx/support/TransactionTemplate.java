package com.diy.framework.tx.support;

import com.diy.framework.tx.PlatformTransactionManager;
import com.diy.framework.tx.TransactionStatus;
import lombok.RequiredArgsConstructor;

import java.util.function.Consumer;

/**
 * 트랜잭션 시작, 커밋, 롤백을 대신 처리하고 비즈니스 로직만 콜백으로 받음
 */
@RequiredArgsConstructor
public class TransactionTemplate {

    private final PlatformTransactionManager txManager;

    public <T> T execute(TransactionCallback<T> action) {
        TransactionStatus status = txManager.getTransaction();
        T result = null;

        try {
            result = action.doInTransaction(status);
        } catch (RuntimeException | Error e) {
            rollbackOnException(status, e);
            throw e;
        }
        txManager.commit(status);
        return result;
    }

    public void executeWithoutResult(Consumer<TransactionStatus> action) {
        execute(status -> {
            action.accept(status);
            return null;
        });
    }

    private void rollbackOnException(TransactionStatus status, Throwable originalException) {
        try {
            txManager.rollback(status);
        } catch (RuntimeException | Error e) {
            originalException.addSuppressed(e);
        }
    }
}
