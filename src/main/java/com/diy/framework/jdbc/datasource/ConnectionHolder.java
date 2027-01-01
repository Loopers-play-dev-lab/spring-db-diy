package com.diy.framework.jdbc.datasource;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;

/**
 * 하나의 실제 트랜잭션이 쓰는 커넥션과 롤백 표시를 함께 보관
 */
@Getter
@RequiredArgsConstructor
public class ConnectionHolder {

    private final Connection connection;
    private boolean rollbackOnly;

    void markRollbackOnly() {
        this.rollbackOnly = true;
    }
}
