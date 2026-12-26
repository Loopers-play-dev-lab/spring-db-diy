package com.diy.framework.trasaction.support;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.trasaction.PlatformTransactionManager;
import com.diy.framework.trasaction.TransactionStatus;

import java.util.function.Consumer;

@Component
public class TransactionTemplate {
    private final PlatformTransactionManager transactionManager;

    public TransactionTemplate(PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public <T> T execute(final TransactionCallback<T> callback) {
        final TransactionStatus status = transactionManager.getTransactionStatus();

        T result = null;
        try {
            result = callback.doInTransaction(status);
        } catch (Exception e) {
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
