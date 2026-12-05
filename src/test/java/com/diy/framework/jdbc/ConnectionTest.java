package com.diy.framework.jdbc;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.*;

@Slf4j
class ConnectionTest {

    @Test
    @DisplayName("커넥션 생성하기")
    void getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
        assertThat(connection).isNotNull();

        // 자원 정리
        connection.close();
    }

    @Test
    @DisplayName("member 저장하기")
    void saveMember() throws SQLException {
        Connection connection = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
        PreparedStatement pstmt = connection.prepareStatement("insert into member(member_id, money) values(?, ?)");
        pstmt.setString(1, "memberA");
        pstmt.setInt(2, 10000);
        int row = pstmt.executeUpdate();
        assertThat(row).isEqualTo(1);

        // 자원 정리
        pstmt.close();
        connection.close();
    }

    @Test
    @DisplayName("member 조회하기 - money 값 출력하기")
    void findMember() throws SQLException {
        Connection connection = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
        PreparedStatement pstmt = connection.prepareStatement("select * from member where member_id = ?");
        pstmt.setString(1, "memberA");
        ResultSet rs = pstmt.executeQuery();
        if (rs.next()) {
            String memberId = rs.getString("member_id");
            int money = rs.getInt("money");
            log.info("memberId={}, money={}", memberId, money);
            assertThat(money).isEqualTo(10000);
        }

        // 자원 정리
        rs.close();
        pstmt.close();
        connection.close();
    }

    @Test
    @DisplayName("자원 정리하기")
    void closeResources() throws SQLException {
        Connection connection = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
        PreparedStatement pstmt = connection.prepareStatement("select * from member");
        ResultSet rs = pstmt.executeQuery();

        // 자원 정리
        rs.close();
        pstmt.close();
        connection.close();

        assertThat(rs.isClosed()).isTrue();
        assertThat(pstmt.isClosed()).isTrue();
        assertThat(connection.isClosed()).isTrue();
    }
}
