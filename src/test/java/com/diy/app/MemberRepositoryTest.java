package com.diy.app;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    private final MemberRepository cut = new MemberRepository();
    private static final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String username = "sa";
    private static final String password = "";

    @BeforeEach
    void setUp() throws SQLException {
        try (final Connection connection = DriverManager.getConnection(url, username, password);
             final Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS member");
            stmt.execute("""
            CREATE TABLE member (
                member_id varchar(100) PRIMARY KEY,
                money VARCHAR(100)
            )
        """);
        }
    }

    @DisplayName("save")
    @Test
    public void save() throws Exception {
        // given
        final Member member = new Member("member1", 0);
        final Connection connection = DriverManager.getConnection(url, username, password);

        // when
        cut.save(connection, member);

        // then
        final ResultSet resultSet = DriverManager.getConnection(url, username, password)
                .createStatement()
                .executeQuery("SELECT COUNT(*) FROM member");
        resultSet.next();
        final int result = resultSet.getInt(1);

        assertThat(result).isEqualTo(1);
    }

    @DisplayName("findById")
    @Test
    public void findById() throws Exception {
        // given
        final Member member = new Member("member1", 0);
        DriverManager.getConnection(url, username, password)
                .createStatement()
                .execute("insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")");

        final Connection connection = DriverManager.getConnection(url, username, password);

        // when
        final Member result = cut.findById(connection, member.getMemberId());

        // then
        assertThat(result).extracting("memberId", "money")
                .containsExactlyInAnyOrder(member.getMemberId(), member.getMoney());
    }

    @DisplayName("update")
    @Test
    public void update() throws Exception {
        // given
        final Member member = new Member("member1", 0);
        DriverManager.getConnection(url, username, password)
                .createStatement()
                .execute("insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")");

        final Connection connection = DriverManager.getConnection(url, username, password);
        member.setMoney(1000);

        // when
        cut.update(connection, member);

        // then
        final ResultSet resultSet = DriverManager.getConnection(url, username, password)
                .createStatement()
                .executeQuery("SELECT * FROM member where member_id = \'" + member.getMemberId() + "\'");
        resultSet.next();
        final int result = resultSet.getInt("money");

        assertThat(result).isEqualTo(1000);
    }

    @DisplayName("delete")
    @Test
    public void delete() throws Exception {
        // given
        final Member member = new Member("member1", 0);
        DriverManager.getConnection(url, username, password)
                .createStatement()
                .execute("insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")");

        final Connection connection = DriverManager.getConnection(url, username, password);

        // when
        cut.delete(connection, member.getMemberId());

        // then
        final ResultSet resultSet = DriverManager.getConnection(url, username, password)
                .createStatement()
                .executeQuery("SELECT COUNT(*) FROM member");
        resultSet.next();
        final int result = resultSet.getInt(1);

        assertThat(result).isEqualTo(0);
    }
}