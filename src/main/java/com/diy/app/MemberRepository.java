package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class MemberRepository {

    private final DataSource dataSource;

    public MemberRepository(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member) throws SQLException {
        final String sql = "INSERT INTO member(member_id, money) VALUES (?, ?)";

        try (
                Connection con = dataSource.getConnection();
                PreparedStatement preparedStatement = con.prepareStatement(sql)
        ) {
            preparedStatement.setString(1, member.getMemberId());
            preparedStatement.setInt(2, member.getMoney());
            preparedStatement.executeUpdate();
        }
    }

    public Member findById(final String memberId) throws SQLException {
        final String sql = "SELECT * FROM member WHERE member_id = ?";

        try (
                Connection con = dataSource.getConnection();
                PreparedStatement preparedStatement = con.prepareStatement(sql);
        ) {
            preparedStatement.setString(1, memberId);

            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return new Member(
                            resultSet.getString("member_id"),
                            resultSet.getInt("money")
                    );
                }

                return null;
            }
        }
    }

    public void update(final String memberId, final int money) throws SQLException {
        final String sql = "UPDATE member SET money = ? WHERE member_id = ?";

        try (
                Connection con = dataSource.getConnection();
                PreparedStatement preparedStatement = con.prepareStatement(sql);
        ) {
            preparedStatement.setInt(1, money);
            preparedStatement.setString(2, memberId);
            preparedStatement.executeUpdate();
        }
    }

    public void delete(final String memberId) throws SQLException {
        final String sql = "DELETE FROM member WHERE member_id = ?";

        try (
                Connection con = dataSource.getConnection();
                PreparedStatement preparedStatement = con.prepareStatement(sql);
        ) {
            preparedStatement.setString(1, memberId);
            preparedStatement.executeUpdate();
        }
    }
}
