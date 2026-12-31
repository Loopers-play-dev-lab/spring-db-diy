package com.diy.framework.jdbc.transaction;

import java.sql.SQLException;

public class TransactionTemplate {

    private final TransactionManager transactionManager;

    public TransactionTemplate(final TransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    public <T> T execute(TransactionExecute<T> execute) throws SQLException {
        transactionManager.begin();
        T result = null;

        try {
            result = execute.apply();
            transactionManager.commit();
        } catch (Exception e) {
            transactionManager.rollback();
            throw e;
        } finally {
            transactionManager.close();
        }

        return result;
    }

    public void executeWithoutResult(TransactionExecuteWithoutResult execute) throws SQLException {
        transactionManager.begin();
        try {
            execute.apply();
            transactionManager.commit();
        } catch (Exception e) {
            transactionManager.rollback();
            throw e;
        } finally {
            transactionManager.close();
        }
    }
}
