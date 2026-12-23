package com.diy.framework.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static com.diy.framework.jdbc.TestConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ConnectionPracticeTest {

    private static final String memberId = "memberA";
    private static final int money  = 10000;


    @BeforeEach
    void setUp() {
        Connection conn = null;
        Statement stmt = null;

        try {
            conn = DriverManager.getConnection(url, username, password);
            stmt = conn.createStatement();

            // 테이블 생성
            stmt.executeUpdate("DROP TABLE IF EXISTS member");
            stmt.executeUpdate("CREATE TABLE member ("
                                    + "member_id VARCHAR(20) NOT NULL, "
                                    + "money INT NOT NULL, "
                                    + "PRIMARY KEY (member_id))");
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            // 자원 닫기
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
    void memberInsertAndFind() throws SQLException {

        Connection conn = null;
        PreparedStatement insertPsm = null;   // INSERT
        PreparedStatement selectPsm = null;   // SELECT
        ResultSet rs = null;

        try{
            // 커넥션 생성
            conn = DriverManager.getConnection(url, username, password);


            // insert
            insertPsm = conn.prepareStatement("INSERT INTO member(member_id, money) VALUES (?, ?)");
            insertPsm.setString(1, memberId);
            insertPsm.setInt(2, money);

            int count = insertPsm.executeUpdate();
            System.out.println("insert count => "+count);
            assertThat(count).isEqualTo(1);   // 1건이 들어갔는지


            // select
            selectPsm = conn.prepareStatement("SELECT member_id, money FROM member WHERE member_id = ?");
            selectPsm.setString(1, memberId);
            rs = selectPsm.executeQuery();

            assertThat(rs.next()).isTrue();   // 조회 결과가 있는지

            String findMemberId = rs.getString("member_id");
            int findMoney = rs.getInt("money");
            System.out.println("select member_id => " + findMemberId);
            System.out.println("select money => " + findMoney);

            assertThat(findMemberId).isEqualTo(memberId);   // 넣은 값과 같은지
            assertThat(findMoney).isEqualTo(money);




        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            // 자원 닫기
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.out.println("rs close error => " + e.getMessage());
                }
            }
            if (selectPsm != null) {
                try {
                    selectPsm.close();
                } catch (SQLException e) {
                    System.out.println("selectPsm close error => " + e.getMessage());
                }
            }
            if (insertPsm != null) {
                try {
                    insertPsm.close();
                } catch (SQLException e) {
                    System.out.println("insertPsm close error => " + e.getMessage());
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




}


