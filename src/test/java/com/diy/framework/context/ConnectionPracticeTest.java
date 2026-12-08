package com.diy.framework.context;

import com.diy.app.Member;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.*;

public class ConnectionPracticeTest {

    @BeforeEach
    void setUpSchema() throws SQLException {
        ConnectionUtil.initSchema();
    }

    @Test
    void insertAndFind() throws SQLException {
        String insert = "insert into member(member_id, money) values (?, ?)";
        Member member = new Member("1", 10000);
        try (Connection connection = ConnectionUtil.getConnection();
             PreparedStatement ps = connection.prepareStatement(insert)) {

            ps.setString(1, member.getMemberId());
            ps.setLong(2, member.getMoney());

            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("사용자 삽입 실패", e);
        }

        int money = 0;
        try(Connection cn = ConnectionUtil.getConnection();
        PreparedStatement ps = cn.prepareStatement("select money from member where member.member_id = ?")){
            ps.setString(1, member.getMemberId());
            ResultSet resultSet = ps.executeQuery();
            while(resultSet.next()) {
                money = resultSet.getInt("money");
            }
        }

        Assertions.assertThat(money).isEqualTo(member.getMoney());
    }
}
