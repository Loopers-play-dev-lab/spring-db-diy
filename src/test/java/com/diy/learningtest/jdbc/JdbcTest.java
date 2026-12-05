package com.diy.learningtest.jdbc;

import static org.assertj.core.api.Assertions.assertThat;

import com.diy.framework.jdbc.ConnectionProperties;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

public class JdbcTest {
    @BeforeAll
    static void beforeAll() throws SQLException {
        try (Connection connection = DriverManager.getConnection(
                        ConnectionProperties.H2_URL,
                        ConnectionProperties.H2_USERNAME,
                        ConnectionProperties.H2_PASSWORD);
                Statement statement = connection.createStatement()) {
            statement.execute("runscript from 'classpath:/schema.sql'");
        }
    }

    @Test
    void bindsParametersAndReadsBackInsertedRow() throws SQLException {
        String memberId = "memberA";
        int money = 10_000;

        try (Connection connection = DriverManager.getConnection(
                ConnectionProperties.H2_URL, ConnectionProperties.H2_USERNAME, ConnectionProperties.H2_PASSWORD)) {

            try (PreparedStatement insertStatement =
                    connection.prepareStatement("insert into member (member_id, money) values (?, ?)")) {
                insertStatement.setString(1, memberId);
                insertStatement.setInt(2, money);

                int affectedRows = insertStatement.executeUpdate();

                assertThat(affectedRows).isOne();
            }

            try (PreparedStatement selectStatement =
                    connection.prepareStatement("select money from member where member_id = ?")) {
                selectStatement.setString(1, memberId);

                try (ResultSet resultSet = selectStatement.executeQuery()) {
                    assertThat(resultSet.next()).isTrue();
                    assertThat(resultSet.getInt("money")).isEqualTo(money);
                    assertThat(resultSet.next()).isFalse();
                }
            }
        }
    }
}
