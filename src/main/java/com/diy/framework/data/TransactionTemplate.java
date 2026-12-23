package com.diy.framework.data;

/**
 * 트랜잭션 템플릿
 */
public class TransactionTemplate {

    private final DataSourceTransactionManager transactionManager;

    public TransactionTemplate(DataSourceTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public void executeWithoutResult(final DataSource dataSource, final Runnable action) {
        execute(dataSource, () -> {
            action.run();
            return null;
        });
    }

    public <T> T execute(final DataSource dataSource, final TransactionCallback<T> callback) {
        try {
            transactionManager.begin(dataSource);
            T result = callback.doInTransaction();
            transactionManager.commit(dataSource);
            return result;
        } catch (Exception e) {
            transactionManager.rollback(dataSource);
            throw new IllegalStateException(e);
        }
    }

    @FunctionalInterface
    public interface TransactionCallback<T> {
        T doInTransaction();
    }
}
