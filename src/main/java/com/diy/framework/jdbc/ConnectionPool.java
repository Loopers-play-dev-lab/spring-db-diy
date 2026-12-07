package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class ConnectionPool implements DataSource {

    private final int poolSize;
    private final BlockingQueue<Connection> idleConnections;

    public ConnectionPool(String url, String username, String password, int poolSize) throws SQLException {
        this.poolSize = poolSize;
        this.idleConnections = new ArrayBlockingQueue<>(poolSize);
        for (int i = 0; i < poolSize; i++) {
            idleConnections.add(DriverManager.getConnection(url, username, password));
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        try {
            Connection con = idleConnections.poll(3, TimeUnit.SECONDS);
            if (con == null) {
                throw new SQLException("대기 시간이 지나 커넥션을 획득하지 못했습니다.");
            }
            return con;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("커넥션 대기 중 인터럽트 발생", e);
        }
    }
}
