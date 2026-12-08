package com.diy.framework.jdbc;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Slf4j
class ConnectionPoolTest {

    @Test
    @DisplayName("풀 사이즈만큼 커넥션을 꺼낼 수 있다")
    void getConnectionToPoolSize() throws SQLException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, POOL_SIZE);
        BlockingQueue<Connection> idleConnections = new ArrayBlockingQueue<>(POOL_SIZE);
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
    @DisplayName("풀이 비어 있으면 대기하다가 타임아웃 예외 발생")
    void throwsWhenPoolIsEmpty() throws SQLException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, POOL_SIZE);
        for (int i = 0; i < POOL_SIZE; i++) {
            cp.getConnection();
        }

        assertThatThrownBy(cp::getConnection)
                .isInstanceOf(SQLException.class)
                .hasMessage("대기 시간이 지나 커넥션을 획득하지 못했습니다.");
    }

    @Test
    @DisplayName("close()하면 커넥션이 닫히는 것이 아니라 풀에 반납된다")
    void returnToPoolOnClose() throws SQLException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, 1);
        Connection con = cp.getConnection();
        con.close();

        Connection newCon = cp.getConnection();
        assertThat(newCon).isNotNull();
    }

    @Test
    @DisplayName("close()를 여러번 호출해도 풀에는 한번만 반납된다")
    void returnToPoolOnlyOnce() throws SQLException, NoSuchFieldException, IllegalAccessException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, 2);

        Connection con1 = cp.getConnection();
        Connection con2 = cp.getConnection();
        assertThat(idleCount(cp)).isEqualTo(0);

        con1.close();
        con1.close();

        assertThat(idleCount(cp)).isEqualTo(1);

        Connection con = cp.getConnection();
        assertThatThrownBy(cp::getConnection)
                .isInstanceOf(SQLException.class);

        con2.close();
        con.close();
    }

    @Test
    @DisplayName("반납된 커넥션은 다시 사용할 수 없다")
    void returnedConnectionCannotBeUsed() throws SQLException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, 1);

        Connection con1 = cp.getConnection();
        con1.close();

        assertThat(con1.isClosed()).isTrue();
        assertThatThrownBy(con1::createStatement)
                .isInstanceOf(SQLException.class)
                .hasMessage("이미 반납된 커넥션입니다.");
    }

    private int idleCount(ConnectionPool cp) throws NoSuchFieldException, IllegalAccessException {
        Field field = ConnectionPool.class.getDeclaredField("idleConnections");
        field.setAccessible(true);
        return ((BlockingQueue<?>) field.get(cp)).size();
    }

}