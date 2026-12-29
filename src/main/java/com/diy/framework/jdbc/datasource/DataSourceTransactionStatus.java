package com.diy.framework.jdbc.datasource;

import com.diy.framework.tx.TransactionStatus;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;

@RequiredArgsConstructor
class DataSourceTransactionStatus implements TransactionStatus {

    private final Connection con;
    private boolean completed;

    Connection getConnection() {
        return con;
    }

    void markCompleted() {
        this.completed = true;
    }

    @Override
    public boolean isCompleted() {
        return completed;
    }
}
