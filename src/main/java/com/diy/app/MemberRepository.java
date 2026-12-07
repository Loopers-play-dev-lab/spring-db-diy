package com.diy.app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MemberRepository {

    public MemberRepository(final DataSource dataSource) {
        try {
            Connection conn = dataSource.getConnection();

            final String sql = "create table member (" +
                    "id long AUTO_INCREMENT PRIMARY KEY, " +
                    "memberId VARCHAR(30) UNIQUE, " +
                    "money int" +
                    ");";
            conn.prepareStatement(sql).execute();
        } catch (SQLException e) {
            System.out.println("MemberRepository 생성 중 실패. 메시지: " + e.getMessage());
        }
    }

    public Member findById(final DataSource dataSource, final Long id) throws SQLException {
        ResultSet resultSet = null;
        PreparedStatement preparedStatement = null;
        Connection conn = null;
        try {
            conn = dataSource.getConnection();

            final String sql =
                    "select * from member m where m.id = ?";

            preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setLong(1, id);

            resultSet = preparedStatement.executeQuery();

            String memberId = null;
            Integer money = null;
            while (resultSet.next()) {
                memberId = resultSet.getNString("memberId");
                money = resultSet.getInt("money");
            }

            return new Member(memberId, money);
        } catch (SQLException e) {
            System.out.println("MemberRepository 생성 중 실패. 메시지: " + e.getMessage());
        } finally {
            if (resultSet != null) resultSet.close();
            if (preparedStatement != null) preparedStatement.close();
            if (conn != null) conn.close();
        }
        return null;
    }

    public void save(final DataSource dataSource, final Member member) throws SQLException {
        PreparedStatement preparedStatement = null;
        Connection conn = null;
        try {
            conn = dataSource.getConnection();

            final String sql =
                    "insert into member(memberId, money) " +
                            "values (?, ?)";

            preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1, member.getMemberId());
            preparedStatement.setInt(2, member.getMoney());
            preparedStatement.execute();
            conn.commit();
        } catch (SQLException e) {
            System.out.println("MemberRepository save 중 실패. 메시지: " + e.getMessage());
        } finally {
            if (preparedStatement != null) preparedStatement.close();
            if (conn != null) conn.close();
        }
    }

    public void update(final DataSource dataSource, Long id, String memberId, int money) throws SQLException {
        PreparedStatement preparedStatement = null;
        Connection conn = null;
        try {
            conn = dataSource.getConnection();

            final String sql =
                    "update member " +
                            "set memberId = ?, money = ?" +
                            "where id = ?";

            preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setString(1, memberId);
            preparedStatement.setInt(2, money);
            preparedStatement.setLong(3, id);
            preparedStatement.execute();
            conn.commit();
        } catch (SQLException e) {
            System.out.println("MemberRepository update 중 실패. 메시지: " + e.getMessage());
        } finally {
            if (preparedStatement != null) preparedStatement.close();
            if (conn != null) conn.close();
        }
    }

    public void delete(final DataSource dataSource, Long id) throws SQLException {
        PreparedStatement preparedStatement = null;
        Connection conn = null;

        try {
            conn = dataSource.getConnection();

            final String sql = "delete from member where id = ?";

            preparedStatement = conn.prepareStatement(sql);
            preparedStatement.setLong(1, id);
            preparedStatement.execute();
            conn.commit();
        } catch (SQLException e) {
            System.out.println("MemberRepository delete 중 실패. 메시지: " + e.getMessage());
        } finally {
            if (preparedStatement != null) preparedStatement.close();
            if (conn != null) conn.close();
        }
    }
}
