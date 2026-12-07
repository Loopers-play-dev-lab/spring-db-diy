package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Component
public class MemberRepository {

    private final DataSource dataSource;

    public MemberRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values(?,?)";
        Connection con = null;
        PreparedStatement preparedStatement = null;

        try {
            con = dataSource.getConnection();
            preparedStatement = con.prepareStatement(sql);
            preparedStatement.setString(1, member.getMemberId());
            preparedStatement.setInt(2, member.getMoney());
            preparedStatement.executeUpdate();

        } finally {
            close(con, preparedStatement, null);
        }
    }

    public Optional<Member> findById(final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";
        Connection con = null;
        PreparedStatement preparedStatement = null;
        ResultSet resultSet = null;

        try {
            con = dataSource.getConnection();
            preparedStatement = con.prepareStatement(sql);
            preparedStatement.setString(1, memberId);
            resultSet = preparedStatement.executeQuery();

            if (resultSet.next()) {
                return Optional.of(new Member(resultSet.getString("member_id"), resultSet.getInt("money")));
            }
            return Optional.empty();
        } finally {
            close(con, preparedStatement, resultSet);
        }
    }

    public int update(int money, String memberId) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";
        Connection con = null;
        PreparedStatement preparedStatement = null;

        try {
            con = dataSource.getConnection();
            preparedStatement = con.prepareStatement(sql);
            preparedStatement.setInt(1, money);
            preparedStatement.setString(2, memberId);

            return preparedStatement.executeUpdate();
        } finally {
            close(con, preparedStatement, null);

        }

    }

    public int delete(final String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";
        Connection con = null;
        PreparedStatement preparedStatement = null;

        try {
            con = dataSource.getConnection();
            preparedStatement = con.prepareStatement(sql);
            preparedStatement.setString(1, memberId);

            return preparedStatement.executeUpdate();
        } finally {
            close(con, preparedStatement, null);
        }

    }


    private void close(Connection con, PreparedStatement preparedStatement, final ResultSet resultSet) {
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

        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
