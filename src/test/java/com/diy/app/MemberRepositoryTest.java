package com.diy.app;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    private static final String MEMBER_ID = "memberA";
    private static final int MONEY = 10000;

    private final MemberRepository repository = new MemberRepository();

    @BeforeEach
    void setUp() {
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = DriverManager.getConnection(url, username, password);
            stmt = conn.createStatement();

            stmt.executeUpdate("DROP TABLE IF EXISTS member");
            stmt.executeUpdate("CREATE TABLE member ("
                    + "member_id VARCHAR(20) NOT NULL, "
                    + "money INT NOT NULL, "
                    + "PRIMARY KEY (member_id))");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException e) {
                    System.out.println("stmt close error => " + e.getMessage());
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    System.out.println("conn close error => " + e.getMessage());
                }
            }
        }
    }

    @Test
    void save() throws SQLException {
        Connection conn = null;

        try {
            conn = DriverManager.getConnection(url, username, password);

            int count = repository.save(conn, new Member(MEMBER_ID, MONEY));

            assertThat(count).isEqualTo(1);
        } finally {
            close(conn);
        }
    }

    @Test
    void findById() throws SQLException {
        Connection conn = null;

        try {
            conn = DriverManager.getConnection(url, username, password);

            repository.save(conn, new Member(MEMBER_ID, MONEY));

            Member found = repository.findById(conn, MEMBER_ID);

            assertThat(found.getMemberId()).isEqualTo(MEMBER_ID);
            assertThat(found.getMoney()).isEqualTo(MONEY);
        } finally {
            close(conn);
        }
    }

    @Test
    void update() throws SQLException {
        Connection conn = null;

        try {
            conn = DriverManager.getConnection(url, username, password);

            repository.save(conn, new Member(MEMBER_ID, MONEY));

            int count = repository.update(conn, MEMBER_ID, 20000);

            assertThat(count).isEqualTo(1);
            assertThat(repository.findById(conn, MEMBER_ID).getMoney()).isEqualTo(20000);
        } finally {
            close(conn);
        }
    }

    @Test
    void delete() throws SQLException {
        Connection conn = null;

        try {
            conn = DriverManager.getConnection(url, username, password);

            repository.save(conn, new Member(MEMBER_ID, MONEY));

            int count = repository.delete(conn, MEMBER_ID);

            assertThat(count).isEqualTo(1);
            assertThat(repository.findById(conn, MEMBER_ID).getMemberId()).isNull();
        } finally {
            close(conn);
        }
    }

    private void close(final Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.out.println("conn close error => " + e.getMessage());
            }
        }
    }
}
