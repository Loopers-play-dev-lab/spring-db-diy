package com.diy.framework.jdbc;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static com.diy.framework.jdbc.TestConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ConnectionPoolTest {

    private static final long SHORT_TIMEOUT_MILLIS = 100;

    private ConnectionPool createPool(final int poolSize) {
        return new ConnectionPool(new DriverManagerDataSource(url, username, password), poolSize, SHORT_TIMEOUT_MILLIS);
    }

    @Test
    void initializesConnectionsUpFront() {
        ConnectionPool pool = createPool(3);

        assertThat(pool.availableCount()).isEqualTo(3);
    }

    @Test
    void getConnectionBorrowsFromPool() throws SQLException {
        ConnectionPool pool = createPool(3);

        Connection connection = pool.getConnection();

        assertThat(connection).isNotNull();
        assertThat(pool.availableCount()).isEqualTo(2);
    }

    @Test
    void closeReturnsConnectionToPool() throws SQLException {
        ConnectionPool pool = createPool(3);

        Connection connection = pool.getConnection();
        connection.close();

        assertThat(pool.availableCount()).isEqualTo(3);
    }

    @Test
    void closeTwiceDoesNotReturnTwice() throws SQLException {
        ConnectionPool pool = createPool(3);

        Connection connection = pool.getConnection();
        connection.close();
        connection.close();

        assertThat(pool.availableCount()).isEqualTo(3);
    }

    @Test
    void returnedConnectionCannotBeUsed() throws SQLException {
        ConnectionPool pool = createPool(1);

        Connection connection = pool.getConnection();
        connection.close();

        assertThat(connection.isClosed()).isTrue();
        assertThatThrownBy(connection::createStatement).isInstanceOf(SQLException.class);
    }

    @Test
    void physicalConnectionIsReused() throws SQLException {
        ConnectionPool pool = createPool(1);

        Connection first = pool.getConnection();
        Connection firstPhysical = first.unwrap(Connection.class);
        first.close();

        Connection second = pool.getConnection();
        Connection secondPhysical = second.unwrap(Connection.class);

        assertThat(second).isNotSameAs(first);
        assertThat(secondPhysical).isSameAs(firstPhysical);
        assertThat(secondPhysical.isClosed()).isFalse();

        try (Statement stmt = second.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT 1")) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt(1)).isEqualTo(1);
        } finally {
            second.close();
        }
    }

    @Test
    void throwsWhenPoolIsExhausted() throws SQLException {
        ConnectionPool pool = createPool(2);

        Connection first = pool.getConnection();
        Connection second = pool.getConnection();

        assertThatThrownBy(pool::getConnection)
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("timeout");

        first.close();
        second.close();
    }

    @Test
    void waitingRequestGetsConnectionWhenOneIsReturned() throws Exception {
        ConnectionPool pool = new ConnectionPool(new DriverManagerDataSource(url, username, password), 1, 2000);

        Connection borrowed = pool.getConnection();

        Thread releaser = new Thread(() -> {
            try {
                Thread.sleep(100);
                borrowed.close();
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
        releaser.start();

        Connection waited = pool.getConnection();

        assertThat(waited).isNotNull();
        waited.close();
        releaser.join();
    }

    @Test
    void closeRestoresAutoCommit() throws SQLException {
        ConnectionPool pool = createPool(1);

        Connection first = pool.getConnection();
        first.setAutoCommit(false);
        first.close();

        try (Connection second = pool.getConnection()) {
            assertThat(second.getAutoCommit()).isTrue();
        }
    }

    @Test
    void closeRollsBackUncommittedWork() throws SQLException {
        ConnectionPool pool = createPool(1);

        try (Connection connection = pool.getConnection();
             Statement stmt = connection.createStatement()) {
            stmt.executeUpdate("DROP TABLE IF EXISTS pool_test");
            stmt.executeUpdate("CREATE TABLE pool_test (id INT PRIMARY KEY)");
        }

        Connection first = pool.getConnection();
        first.setAutoCommit(false);
        try (Statement stmt = first.createStatement()) {
            stmt.executeUpdate("INSERT INTO pool_test VALUES (1)");
        }
        first.close();

        try (Connection second = pool.getConnection();
             Statement stmt = second.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM pool_test")) {
            assertThat(rs.next()).isTrue();
            assertThat(rs.getInt(1)).isZero();
        }
    }

    @Test
    void brokenConnectionIsReplacedOnClose() throws SQLException {
        ConnectionPool pool = createPool(1);

        Connection broken = pool.getConnection();
        broken.unwrap(Connection.class).close();
        broken.close();

        assertThat(pool.availableCount()).isEqualTo(1);
        try (Connection replaced = pool.getConnection()) {
            assertThat(replaced.isClosed()).isFalse();
        }
    }

    @Test
    void rejectsNonPositivePoolSize() {
        assertThatThrownBy(() -> createPool(0)).isInstanceOf(IllegalArgumentException.class);
    }
}
