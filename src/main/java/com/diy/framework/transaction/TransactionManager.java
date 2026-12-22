package com.diy.framework.transaction;

public interface TransactionManager {
    void begin();

    void commit();

    void rollback();
}
