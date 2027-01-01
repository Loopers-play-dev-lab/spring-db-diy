package com.diy.framework.jdbc.datasource;

import com.diy.framework.tx.TransactionStatus;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
class DataSourceTransactionStatus implements TransactionStatus {

    private final ConnectionHolder holder;
    private final boolean newTransaction; // 내가 시작했으면 true, 참여했으면 false
    private final ConnectionHolder suspended; // 잠시 멈춘 바깥 트랜잭션, 없으면 null
    private boolean completed;

    void markCompleted() {
        this.completed = true;
    }
}
