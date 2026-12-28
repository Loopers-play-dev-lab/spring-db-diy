package com.diy.framework.transaction.support;

import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;

import java.util.function.Consumer;

public class TransactionTemplate {

    private final PlatformTransactionManager transactionManager;

    public TransactionTemplate(final PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public <T> T execute(final TransactionCallback<T> action) {
        final TransactionStatus status = transactionManager.getTransaction();

        final T result;
        try {
            result = action.doInTransaction(status);
        } catch (RuntimeException | Error e) {
            transactionManager.rollback(status);
            throw e;
        }

        transactionManager.commit(status);
        return result;
    }

    public void executeWithoutResult(final Consumer<TransactionStatus> action) {
        execute(status -> {
            action.accept(status);
            return null;
        });
    }
}
