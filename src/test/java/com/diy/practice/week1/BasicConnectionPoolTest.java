package com.diy.practice.week1;

import com.diy.framework.jdbc.datasource.BasicConnectionPool;
import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static com.diy.practice.week1.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class BasicConnectionPoolTest {

    private static final int POOL_SIZE = 3;

    private BasicConnectionPool pool;

    @BeforeEach
    void setUp() throws Exception {
        pool = BasicConnectionPool.create(H2_URL, H2_USERNAME, H2_PASSWORD, POOL_SIZE);
        final Connection con = pool.getConnection();
        try (Statement st = con.createStatement()) {
            st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
        pool.releaseConnection(con);
    }

    @AfterEach
    void tearDown() throws Exception {
        pool.shutdown();
    }

    @Test
    @DisplayName("생성 시 지정한 개수만큼 커넥션이 만들어진다")
    void createWithSize() {
        assertThat(pool.getSize()).isEqualTo(POOL_SIZE);
        assertThat(pool.getAvailableCount()).isEqualTo(POOL_SIZE);
    }

    @Test
    @DisplayName("커넥션을 꺼내면 사용 가능한 수가 줄고 반납하면 복구된다")
    void getAndRelease() throws Exception {
        final Connection con = pool.getConnection();

        assertThat(pool.getAvailableCount()).isEqualTo(POOL_SIZE - 1);
        assertThat(pool.getSize()).isEqualTo(POOL_SIZE);

        assertThat(pool.releaseConnection(con)).isTrue();
        assertThat(pool.getAvailableCount()).isEqualTo(POOL_SIZE);
    }

    @Test
    @DisplayName("반납한 커넥션은 새로 만들지 않고 재사용된다")
    void reuseConnection() throws Exception {
        final Connection first = pool.getConnection();
        pool.releaseConnection(first);

        final Connection second = pool.getConnection();

        assertThat(second).isSameAs(first);
        assertThat(pool.getSize()).isEqualTo(POOL_SIZE);
    }

    @Test
    @DisplayName("풀이 비어 있으면 SQLException 이 발생한다")
    void exhausted() throws Exception {
        for (int i = 0; i < POOL_SIZE; i++) {
            pool.getConnection();
        }

        assertThatThrownBy(() -> pool.getConnection())
                .isInstanceOf(SQLException.class);
    }

    @Test
    @DisplayName("풀에서 꺼내지 않은 커넥션을 반납하면 false 를 반환한다")
    void releaseUnknownConnection() throws Exception {
        final Connection con = pool.getConnection();
        pool.releaseConnection(con);

        assertThat(pool.releaseConnection(con)).isFalse();
        assertThat(pool.getSize()).isEqualTo(POOL_SIZE);
    }

    @Test
    @DisplayName("풀의 커넥션으로 레포지토리를 사용할 수 있다")
    void useWithRepository() throws Exception {
        final MemberRepository repository = new MemberRepository();
        final Connection con = pool.getConnection();
        try {
            repository.save(con, new Member("memberA", 10_000));
            assertThat(repository.findById(con, "memberA").getMoney()).isEqualTo(10_000);
        } finally {
            pool.releaseConnection(con);
        }
    }
}
