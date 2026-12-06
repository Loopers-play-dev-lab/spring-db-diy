package com.diy.framework.jdbc;

import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.*;
import java.util.NoSuchElementException;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.*;

@Slf4j
class ConnectionTest {

    @BeforeEach
    void setUp() throws SQLException {
        Connection con = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
        Statement stmt = con.createStatement();
        stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
    }

    @Test
    @DisplayName("커넥션 생성하기")
    void getConnection() throws SQLException {
        Connection con = null;

        try {
            con = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
            assertThat(con).isNotNull();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (con != null) con.close();
        }
    }

    @Test
    @DisplayName("member 저장하기")
    void saveMember() throws SQLException {
        Connection con = null;
        PreparedStatement pstmt = null;

        try {
            con = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
            pstmt = con.prepareStatement("insert into member(member_id, money) values(?, ?)");
            pstmt.setString(1, "memberA");
            pstmt.setInt(2, 10000);
            int row = pstmt.executeUpdate();
            assertThat(row).isEqualTo(1);
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (pstmt != null) pstmt.close();
            if (con != null) con.close();
        }
    }

    @Test
    @DisplayName("member 조회하기 - money 값 출력하기")
    void findMember() throws SQLException {
        Connection con = null;
        PreparedStatement pstmt1 = null;
        PreparedStatement pstmt2 = null;
        ResultSet rs = null;
        String memberId = "memberA";

        try {
            con = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);

            // member save
            pstmt1 = con.prepareStatement("insert into member(member_id, money) values(?, ?)");
            pstmt1.setString(1, memberId);
            pstmt1.setInt(2, 10000);
            pstmt1.executeUpdate();

            // member find
            pstmt2 = con.prepareStatement("select * from member where member_id = ?");
            pstmt2.setString(1, memberId);
            rs = pstmt2.executeQuery();
            if (rs.next()) {
                int money = rs.getInt("money");
                log.info("memberId={}, money={}", memberId, money);
                assertThat(money).isEqualTo(10000);
            } else {
                throw new NoSuchElementException("no data found for member id " + memberId);
            }
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (rs != null) rs.close();
            if (pstmt1 != null) pstmt1.close();
            if (pstmt2 != null) pstmt2.close();
            if (con != null) con.close();
        }
    }

    @Test
    @DisplayName("자원 정리하기")
    void closeResources() throws SQLException {
        Connection con = null;
        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            con = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
            pstmt = con.prepareStatement("select * from member");
            rs = pstmt.executeQuery();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (rs != null) {
                rs.close();
                assertThat(rs.isClosed()).isTrue();
            }
            if (pstmt != null) {
                pstmt.close();
                assertThat(pstmt.isClosed()).isTrue();
            }
            if (con != null) {
                con.close();
                assertThat(con.isClosed()).isTrue();
            }
        }
    }
}
