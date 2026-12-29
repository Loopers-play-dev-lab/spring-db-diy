package com.diy.framework.jdbc.datasource;

import java.sql.Connection;

/**
 * 트랜잭션에 묶인 커넥션과 그 트랜잭션의 상태를 함께 들고 있는다.
 * 참여한 쪽과 시작한 쪽이 같은 홀더를 보므로 롤백 표시를 주고받을 수 있다.
 */
public class ConnectionHolder {

    private final Connection connection;
    private boolean rollbackOnly;

    public ConnectionHolder(final Connection connection) {
        this.connection = connection;
    }

    public Connection getConnection() {
        return connection;
    }

    public boolean isRollbackOnly() {
        return rollbackOnly;
    }

    public void setRollbackOnly() {
        this.rollbackOnly = true;
    }
}
