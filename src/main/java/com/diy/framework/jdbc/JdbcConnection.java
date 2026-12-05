package com.diy.framework.jdbc;

import java.sql.*;

public class JdbcConnection {

    public static DataSource dataSource = new DataSourceImpl();

    public static void main(String[] args) throws SQLException {
        Connection conn = dataSource.getConnection();

        final String insertSql = "insert into member(member_id, money) values (?, ?)";
        PreparedStatement statement = conn.prepareStatement(insertSql);
        statement.setString(1, "memberA");
        statement.setInt(2, 10000);
        statement.executeUpdate();
        conn.commit();

        final String selectSql = "select money from member where member_id = ?";
        statement = conn.prepareStatement(selectSql);
        statement.setString(1, "memberA");
        ResultSet resultSet = statement.executeQuery();
        while (resultSet.next()) {
            System.out.println("resultSet.next() = " + resultSet.getString("money"));
        }
        resultSet.close();
        statement.close();
        conn.close();
    }
}
