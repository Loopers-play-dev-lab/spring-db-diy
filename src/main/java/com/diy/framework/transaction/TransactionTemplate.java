package com.diy.framework.transaction;

import com.diy.framework.context.annotation.Component;

import java.util.function.Supplier;

@Component
public class TransactionTemplate {
    private final TransactionManager transactionManager;

    public TransactionTemplate(TransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public <T> T execute(Supplier<T> action) {
        transactionManager.begin();
        T result;
        try {
            result = action.get();
        } catch (RuntimeException e) {
            transactionManager.rollback();
            throw e;
        }
        transactionManager.commit();
        return result;
    }

    public void executeWithoutResult(Runnable action) {
        execute(() -> {
            action.run();
            return null;
        });
    }
}
