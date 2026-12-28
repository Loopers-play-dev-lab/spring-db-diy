package com.diy.framework.data.transaction;

import java.util.function.Consumer;

/**
 * 트랜잭션 템플릿
 */
public class TransactionTemplate {

    private final PlatformTransactionManager transactionManager;

    public TransactionTemplate(PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public void executeWithoutResult(final Consumer<TransactionStatus> action) {
        execute(status -> {
            action.accept(status);
            return null;
        });
    }

    public <T> T execute(final TransactionCallback<T> callback) {
        TransactionStatus status = transactionManager.getTransaction();
        final T result;

        try {
            result = callback.doInTransaction(status);
        } catch (Exception e) {
            transactionManager.rollback(status);
            throw e;
        }

        transactionManager.commit(status);
        return result;
    }

    @FunctionalInterface
    public interface TransactionCallback<T> {
        T doInTransaction(TransactionStatus status);
    }
}
