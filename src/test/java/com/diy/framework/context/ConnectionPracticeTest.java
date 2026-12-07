package com.diy.framework.context;

import com.diy.config.ConnectionConst;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.assertj.core.api.Assertions.assertThat;


public class ConnectionPracticeTest {

    @Test
    void insertAndFind() throws SQLException {
        Connection connection = null;
        PreparedStatement createStatement = null;
        PreparedStatement insertStatement = null;
        PreparedStatement selectStatement = null;
        ResultSet resultSet = null;

        try {
            // 커넥션 생성
            connection = DriverManager.getConnection(ConnectionConst.H2_URL, ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD);

            // 테이블 생성
            createStatement = connection.prepareStatement("create table member (member_id varchar(20) not null, money int not null default 0, primary key (member_id))");
            createStatement.executeUpdate();

            // 저장
            insertStatement = connection.prepareStatement("insert into member(member_id, money) values (?, ?)");
            insertStatement.setString(1, "memberA");
            insertStatement.setInt(2, 10000);
            int count = insertStatement.executeUpdate();

            assertThat(count).isEqualTo(1);

            // 조회
            selectStatement = connection.prepareStatement("select money from member where member_id = ?");
            selectStatement.setString(1, "memberA");
            resultSet = selectStatement.executeQuery();

            assertThat(resultSet.next()).isTrue();

            int money = resultSet.getInt("money");
            System.out.println("money = " + money);
            assertThat(money).isEqualTo(10000);

        } finally {
            // 자원 정리
            try {
                if (resultSet != null) {
                    resultSet.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            try {
                if (selectStatement != null) {
                    selectStatement.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            try {
                if (insertStatement != null) {
                    insertStatement.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            try {
                if (createStatement != null) {
                    createStatement.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }

            try {
                if (connection != null) {
                    connection.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
