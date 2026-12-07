package com.diy.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DriverManagerDataSource implements DataSource {

    private final String URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private final String USER_NAME = "sa";
    private final String PASSWORD = "";

    private ConnectionPool connectionPool = null;

    // 1. 생성 시 ConnectionPool에 PooledConnection 전달함.
    public DriverManagerDataSource() {
        try {
            connectionPool = new ConnectionPool();
            connectionPool.init(URL, USER_NAME, PASSWORD);
        } catch (SQLException e) {
            System.out.println("오류 발생. 메시지: " + e.getMessage());
        }
    }

    @Override
    public Connection getConnection() {
        return connectionPool.getConnection();
    }
}
