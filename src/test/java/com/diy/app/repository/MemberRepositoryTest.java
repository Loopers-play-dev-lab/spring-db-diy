package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.jdbc.datasource.pool.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.pool.DataSourceConnectionPool;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.jdbc.core.JDBCContext;
import com.diy.framework.jdbc.core.JDBCStatement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import javax.annotation.Nonnull;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    private MemberRepository repository;
    private ConnectionPool connectionPool;

    @BeforeEach
    void setUp() throws SQLException, InterruptedException {
        DataSource dataSource = new DriverManagerDataSource();
        connectionPool = new DataSourceConnectionPool(dataSource, 2);
        JDBCContext jdbcContext = new JDBCContext(connectionPool);

        this.repository = new MemberRepository(jdbcContext);

        String sql = "CREATE TABLE IF NOT EXISTS member (member_id VARCHAR(255) PRIMARY KEY, money INT)";
        jdbcContext.workWithStatementStrategy(new JDBCStatement(sql));
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connectionPool != null) {
            connectionPool.tearDown();
        }
    }

    @Nonnull
    private static Member createMember() {
        Member member = new Member("y", 1000);
        return member;
    }

    private Member saveMember() throws SQLException, InterruptedException {
        Member member = createMember();
        repository.save(member);

        return member;
    }

    @Test
    @DisplayName("멤버 정보를 저장한다")
    void save() throws SQLException, InterruptedException {
        Member member = createMember();
        int result = repository.save(member);

        assertThat(result).isEqualTo(1);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 찾는다")
    void findById() throws SQLException, InterruptedException {
        Member member = saveMember();
        Member result = repository.findById(member.getMemberId());

        assertThat(result).isEqualTo(member);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 업데이트한다")
    void update() throws SQLException, InterruptedException {
        int money = 2000;
        Member member = saveMember();
        member.setMoney(money);

        int result = repository.update(member);

        Member updatedMember = repository.findById(member.getMemberId());
        assertThat(result).isEqualTo(1);
        assertThat(updatedMember.getMoney()).isEqualTo(money);
    }

    @Test
    @DisplayName("멤버 정보를 member_id를 이용하여 삭제한다")
    void delete() throws SQLException, InterruptedException {
        Member member = saveMember();
        int result = repository.delete(member);

        assertThat(result).isEqualTo(1);
        assertThat(repository.findById(member.getMemberId()))
                .isNull();
    }
}