package com.diy.framework.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** 호출할 때마다 DriverManager 로 새 커넥션을 만든다. 닫는 것은 호출한 쪽의 책임이다. */
public class DriverManagerDataSource implements DataSource {

    private final String url;
    private final String username;
    private final String password;

    public DriverManagerDataSource(final String url, final String username, final String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
