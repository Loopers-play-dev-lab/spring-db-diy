package com.diy.framework.transaction;

import java.util.Objects;

public class TransactionTemplate {

    private final TransactionManager transactionManager;

    public TransactionTemplate(TransactionManager transactionManager) {
        this.transactionManager = Objects.requireNonNull(transactionManager);
    }

    public <T> T execute(TransactionCallback<T> callback) {
        Objects.requireNonNull(callback);
        TransactionStatus status = transactionManager.getTransaction();
        try {
            T result = callback.execute();
            transactionManager.commit(status);
            return result;
        } catch (Exception e) {
            try {
                transactionManager.rollback(status);
            } catch (RuntimeException rollbackException) {
                e.addSuppressed(rollbackException);
            }
            throw new IllegalStateException(e);
        }
    }

    public void executeWithoutResult(TransactionCallbackWithoutResult callback) {
        Objects.requireNonNull(callback);
        execute(() -> {
            callback.execute();
            return null;
        });
    }

    @FunctionalInterface
    public interface TransactionCallback<T> {
        T execute() throws Exception;
    }

    @FunctionalInterface
    public interface TransactionCallbackWithoutResult {
        void execute() throws Exception;
    }
}
