package com.diy.framework.jdbc;

import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.util.Objects;

/** 현재 스레드에서 진행 중인 JDBC 트랜잭션의 커넥션을 보관한다. */
@Component
public class JdbcConnectionHolder {

    private final ThreadLocal<Connection> transactionConnection = new ThreadLocal<>();

    public Connection getConnection() {
        return transactionConnection.get();
    }

    public void bind(Connection connection) {
        Objects.requireNonNull(connection, "connection");
        if (transactionConnection.get() != null) {
            throw new IllegalStateException("현재 스레드에 트랜잭션 커넥션이 이미 연결되어 있습니다.");
        }
        transactionConnection.set(connection);
    }

    public Connection unbind() {
        Connection connection = transactionConnection.get();
        transactionConnection.remove();
        return connection;
    }
}
