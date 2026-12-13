package com.diy.framework.jdbc.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 호출할 때마다 새 커넥션을 만드는 DataSource. 커넥션 풀과 달리 재사용하지 않는다.
 */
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
