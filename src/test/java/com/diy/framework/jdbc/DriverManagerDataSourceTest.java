package com.diy.framework.jdbc;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static com.diy.framework.jdbc.TestConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;

class DriverManagerDataSourceTest {

    @Test
    void getConnection() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(url, username, password);

        try (Connection conn = dataSource.getConnection()) {
            assertThat(conn).isNotNull();
            assertThat(conn.isClosed()).isFalse();
        }
    }

    @Test
    void getConnection_returnsNewConnectionEachTime() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(url, username, password);

        try (Connection first = dataSource.getConnection();
             Connection second = dataSource.getConnection()) {
            assertThat(first).isNotSameAs(second);
        }
    }
}
