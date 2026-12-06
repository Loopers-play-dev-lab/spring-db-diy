package com.diy.learningtest.jdbc;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class JdbcTest {
    private static final String URL = "jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "";

    @BeforeEach
    void setUp() throws SQLException {
        try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
                Statement statement = connection.createStatement()) {
            statement.execute("runscript from 'classpath:/schema.sql'");
        }
    }

    @Test
    void bindsParametersAndReadsBackInsertedRow() throws SQLException {
        String memberId = "memberA";
        int money = 10_000;

        try (Connection connection = DriverManager.getConnection(URL, USERNAME, PASSWORD)) {
            try (PreparedStatement insert =
                    connection.prepareStatement("insert into member (member_id, money) values (?, ?)")) {
                insert.setString(1, memberId);
                insert.setInt(2, money);

                int affectedRows = insert.executeUpdate();

                assertThat(affectedRows).isOne();
            }

            try (PreparedStatement select =
                    connection.prepareStatement("select money from member where member_id = ?")) {
                select.setString(1, memberId);
                try (ResultSet resultSet = select.executeQuery()) {
                    assertThat(resultSet.next()).isTrue();
                    assertThat(resultSet.getInt("money")).isEqualTo(money);
                    assertThat(resultSet.next()).isFalse();
                }
            }
        }
    }
}
