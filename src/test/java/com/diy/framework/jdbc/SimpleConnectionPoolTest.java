package com.diy.framework.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class SimpleConnectionPoolTest {
    private static final int POOL_SIZE = 2;

    private DataSource pool;

    @BeforeEach
    void setUp() throws SQLException {
        final DataSource delegate = new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);
        pool = new SimpleConnectionPool(delegate, POOL_SIZE, Duration.ofMillis(50));
    }

    @Test
    @DisplayName("close 하면 풀로 돌아와 계속 빌릴 수 있다")
    void close_하면_풀로돌아와_계속_빌릴수있다() throws SQLException {
        for (int i = 0; i < POOL_SIZE * 10; i++) {
            try (final Connection connection = pool.getConnection()) {
                assertThat(connection.isValid(1)).isTrue();
            }
        }
    }

    @Test
    @DisplayName("close해도 원본 커넥션은 끊기지 않는다")
    void close해도_원본커넥션은_끊기지않는다() throws SQLException {
        final Connection connection = pool.getConnection();
        final Connection target = connection.unwrap(Connection.class);

        connection.close();

        assertThat(target.isClosed()).isFalse();
    }

    @Test
    @DisplayName("모두 빌려간 상태면 기다리다가 예외를 던진다")
    void 모두_빌려간_상태면_기다리다가_예외를_던진다() throws SQLException {
        pool.getConnection();
        pool.getConnection();

        assertThatThrownBy(pool::getConnection)
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("커넥션을 빌리지 못했습니다");
    }

    @Test
    @DisplayName("두번 close해도 한 번만 반납한다")
    void 두번_close해도_한번만_반납한다() throws SQLException {
        final Connection connection = pool.getConnection();
        connection.close();
        connection.close();

        pool.getConnection();
        pool.getConnection();

        assertThatThrownBy(pool::getConnection).isInstanceOf(SQLException.class);
    }
}
