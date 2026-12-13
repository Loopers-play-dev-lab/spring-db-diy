package com.diy.app;

import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

class ConnectionPracticeTest {

    @Test
    void insertAndFind() throws SQLException {
        try (Connection connection = DriverManager.getConnection(
                ConnectionConst.H2_URL,
                ConnectionConst.H2_USERNAME,
                ConnectionConst.H2_PASSWORD
        )) {
            try (Statement statement = connection.createStatement()) {
                statement.execute("""
                        create table if not exists member (
                            member_id varchar(20) primary key,
                            money int not null
                        )
                        """);
            }

            String insertSql = "insert into member(member_id, money) values (?, ?)";
            try (PreparedStatement pstmt = connection.prepareStatement(insertSql)) {
                // PreparedStatement는 ? 위치에 따라 인덱스를 지정해야 한다.
                pstmt.setString(1, "memberA");
                pstmt.setInt(2, 10000);
                pstmt.executeUpdate();
            }

            String selectSql = "select money from member where member_id = ?";
            try (PreparedStatement selectPstmt = connection.prepareStatement(selectSql)) {
                selectPstmt.setString(1, "memberA");

                try (ResultSet rs = selectPstmt.executeQuery()) {
                    assertThat(rs.next()).isTrue();
                    assertThat(rs.getInt("money")).isEqualTo(10000);
                }
            }
        }
    }
}
