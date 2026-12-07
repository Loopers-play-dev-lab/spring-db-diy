package com.diy.framework.jdbc;

import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.assertj.core.api.Assertions.assertThat;

public class ConnectionPracticeTest {
    @Test
    void insertAndFind() throws SQLException {
        Connection conn = null;
        PreparedStatement query = null;
        ResultSet rst = null;

        try {
            // 1. 커넥션 얻기
            conn = DriverManager.getConnection(ConnectionConst.H2_URL, ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD);

            // 테이블 생성
            query = conn.prepareStatement("drop table if exists member;");
            query.executeUpdate();
            query.close();

            query = conn.prepareStatement("create table member\n" +
                    "(\n" +
                    "    member_id varchar(20) not null,\n" +
                    "    money     int         not null default 0,\n" +
                    "    primary key (member_id)\n" +
                    ");");
            query.executeUpdate();
            query.close();

            // 2. 저장하기
            String memberId = "memberA";
            int money = 10000;

            query = conn.prepareStatement("insert into member(member_id, money) values (?, ?)");
            query.setString(1, memberId);
            query.setInt(2, money);
            query.executeUpdate();
            query.close();

            // 3. 조회하기
            query = conn.prepareStatement("select money from member where member_id = ?");
            query.setString(1, memberId);
            rst = query.executeQuery();

            // 테스트 검증
            assertThat(rst.next()).isTrue();
            assertThat(rst.getInt("money")).isEqualTo(money);

        } finally {
            // 4. 자원 정리
            if (rst != null) {
                try {
                    rst.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
            if (query != null) {
                try {
                    query.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
            if (conn != null) {
                try {
                    conn.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
        }
    }
}
