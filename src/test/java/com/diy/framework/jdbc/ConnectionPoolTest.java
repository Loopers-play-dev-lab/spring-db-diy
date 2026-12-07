package com.diy.framework.jdbc;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Slf4j
class ConnectionPoolTest {

    @Test
    @DisplayName("풀 사이즈만큼 커넥션을 꺼낼 수 있다")
    void getConnectionToPoolSize() throws SQLException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, POOL_SIZE);
        List<Connection> idleConnections = new ArrayList<>();
        for (int i = 0; i < POOL_SIZE; i++) {
            Connection con = cp.getConnection();
            idleConnections.add(con);
            log.info(con.toString());
        }
        assertEquals(POOL_SIZE, idleConnections.size());
        for (Connection con : idleConnections) {
            assertFalse(con.isClosed());
        }
    }

    @Test
    @DisplayName("풀이 비어 있으면 예외 발생")
    void throwsWhenPoolIsEmpty() throws SQLException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, POOL_SIZE);
        for (int i = 0; i < POOL_SIZE; i++) {
            cp.getConnection();
        }

        assertThatThrownBy(cp::getConnection)
                .isInstanceOf(NoSuchElementException.class);
    }

}