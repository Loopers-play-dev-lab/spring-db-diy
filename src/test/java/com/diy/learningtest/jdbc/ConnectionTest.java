package com.diy.learningtest.jdbc;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.junit.jupiter.api.Test;

public class ConnectionTest {
  @Test
  void insertAndFind() throws SQLException {
    try (Connection connection = DriverManager.getConnection(
        ConnectionConst.H2_URL,
        ConnectionConst.H2_USERNAME,
        ConnectionConst.H2_PASSWORD)) {

      try (PreparedStatement ps = connection.prepareStatement("insert into member (member_id, money) values (?, ?)")) {
        ps.setString(1, "memberA");
        ps.setInt(2, 10_000);

        int rows = ps.executeUpdate();

        assertThat(rows).isOne();
      }

      try (PreparedStatement ps = connection.prepareStatement("select money from member where member_id = ?")) {
        ps.setString(1, "memberA");

        ResultSet resultSet = ps.executeQuery();

        assertThat(resultSet.next()).isTrue();
        assertThat(resultSet.getInt("money")).isEqualTo(10_000);
      }
    }
  }
}
