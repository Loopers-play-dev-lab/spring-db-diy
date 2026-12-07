package com.diy.app;

import org.h2.engine.Session;
import org.h2.jdbc.JdbcConnection;

import java.sql.Connection;
import java.sql.SQLException;

public abstract class PooledConnection implements Connection {

    private static ConnectionPool managingConnectionPool = null;
    private static Integer number = null;

    public void init(ConnectionPool connectionPool, Integer inputNumber) {
        managingConnectionPool = connectionPool;
        number = inputNumber;
    }

    @Override
    public void close() throws SQLException {
        // 2. 반환 시 커넥션 풀(ConnectionPool)로 이동
        managingConnectionPool.returnConnection(number);
    }
}
