package com.diy.framework.jdbc.datasource;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static com.diy.common.ConnectionConst.*;
import static org.junit.jupiter.api.Assertions.*;

public class ConnectionPoolTest {

    private ConnectionPool connectionPool;

    @Test
    @DisplayName("풀이 비어 있으면 타임아웃 후 예외가 발생한다")
    public void testPoolEmpty() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(JDBC_URL, JDBC_USER_NAME, JDBC_PASSWORD);
        connectionPool = new ConnectionPool(dataSource, 1, 100);
        connectionPool.getConnection();
        assertThrows(SQLException.class, () -> connectionPool.getConnection());
    }

    @Test
    @DisplayName("close() 후 다시 빌릴 수 있다")
    public void testCloseGet() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(JDBC_URL, JDBC_USER_NAME, JDBC_PASSWORD);
        connectionPool = new ConnectionPool(dataSource, 1, 100);
        Connection connection = connectionPool.getConnection();
        connection.close();
        assertDoesNotThrow(() -> connectionPool.getConnection());
    }

    @Test
    @DisplayName("close()는 반납만 하고, 진짜 연결은 살아 있어야 한다")
    public void testClose() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(JDBC_URL, JDBC_USER_NAME, JDBC_PASSWORD);
        connectionPool = new ConnectionPool(dataSource, 1, 100);
        Connection connection = connectionPool.getConnection();
        connection.close();
        connection = connectionPool.getConnection();
        assertFalse(connection.isClosed());
    }
}
