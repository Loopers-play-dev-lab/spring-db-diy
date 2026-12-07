package com.diy.app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class MemberRepository {

    public void save(final Connection con, final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values(?,?)";
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = con.prepareStatement(sql);
            preparedStatement.setString(1, member.getMemberId());
            preparedStatement.setInt(2, member.getMoney());
            preparedStatement.executeUpdate();

        } finally {
            close(preparedStatement, null);
        }
    }

    public Optional<Member> findById(final Connection con, final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            preparedStatement = con.prepareStatement(sql);
            preparedStatement.setString(1, memberId);
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(new Member(resultSet.getString("member_id"), resultSet.getInt("money")));
            }
            return Optional.empty();
        } finally {
            close(preparedStatement, resultSet);
        }
    }

    public int update(final Connection con, int money, String memberId) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = con.prepareStatement(sql);
            preparedStatement.setInt(1, money);
            preparedStatement.setString(2, memberId);

            return preparedStatement.executeUpdate();
        } finally {
            close(preparedStatement, null);

        }

    }

    public int delete(final Connection con, final String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = con.prepareStatement(sql);
            preparedStatement.setString(1, memberId);

            return preparedStatement.executeUpdate();
        } finally {
            close(preparedStatement, null);
        }

    }


    private void close(PreparedStatement preparedStatement, final ResultSet resultSet) {
        if (resultSet != null) {
            try {
                resultSet.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }

        if (preparedStatement != null) {
            try {
                preparedStatement.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
