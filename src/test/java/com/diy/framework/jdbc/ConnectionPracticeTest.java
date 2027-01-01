package com.diy.framework.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ConnectionPracticeTest {
    @BeforeEach
    void setUp() throws SQLException {
        try (final Connection connection = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
             final PreparedStatement statement = connection.prepareStatement("runscript from 'classpath:schema.sql'")) {
            statement.execute();
        }
    }

    @Test
    void insertAndFind() throws SQLException {
        try (final Connection connection = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD)) {
            try (final PreparedStatement insert =
                         connection.prepareStatement("insert into member(member_id, money) values (?, ?)")) {
                insert.setString(1, "memberA");
                insert.setInt(2, 10000);
                insert.executeUpdate();
            }

            try (final PreparedStatement select =
                    connection.prepareStatement("select money from member where member_id = ?")) {
                select.setString(1, "memberA");

                try (final ResultSet resultSet = select.executeQuery()) {
                    assertThat(resultSet.next()).isTrue();

                    final int money = resultSet.getInt("money");
                    System.out.println("money = " + money);
                    assertThat(money).isEqualTo(10000);
                }
            }
        }
    }
}
