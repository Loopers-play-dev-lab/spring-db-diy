package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class ConnectionPool implements DataSource {

    private final int poolSize;
    private final List<Connection> idleConnections = new ArrayList<>();

    public ConnectionPool(String url, String username, String password, int poolSize) throws SQLException {
        this.poolSize = poolSize;
        for (int i = 0; i < poolSize; i++) {
            idleConnections.add(DriverManager.getConnection(url, username, password));
        }
    }

    @Override
    public Connection getConnection() {
        if (idleConnections.isEmpty()) {
            throw new NoSuchElementException("유휴 커넥션이 존재하지 않습니다.");
        }
        return idleConnections.remove(0);
    }
}
