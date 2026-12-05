package com.diy.framework.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import java.sql.*;

public class CRUDJdbc {

    public static DataSource dataSource = new DataSourceImpl();

    public static void main(String[] args) throws SQLException {
        Connection conn = dataSource.getConnection();
        save(conn);
        findById(conn);
        update(conn);
        findById(conn);
        delete(conn);

        conn.close();
    }

    private static void delete(Connection conn) throws SQLException {
        PreparedStatement statement;
        final String deleteSql = "delete from member where member_id = ?";
        statement = conn.prepareStatement(deleteSql);
        statement.setString(1, "memberA");
        statement.executeUpdate();
        conn.commit();
        statement.close();
    }

    private static void update(Connection conn) throws SQLException {
        PreparedStatement statement;
        final String updateSql = "update member set money = ? where member_id = ?";
        statement = conn.prepareStatement(updateSql);
        statement.setInt(1, 20000);
        statement.setString(2, "memberA");
        statement.executeUpdate();
        conn.commit();
        statement.close();
    }

    private static int findById(Connection conn) throws SQLException {
        PreparedStatement statement;
        final String selectSql = "select money from member where member_id = ?";
        statement = conn.prepareStatement(selectSql);
        statement.setString(1, "memberA");
        statement.executeQuery();
        ResultSet resultSet = statement.getResultSet();
        int money = 0;
        if (resultSet.next()) {
            money = resultSet.getInt("money");
            System.out.println("money = " + money);
        }
        resultSet.close();
        statement.close();
        return money;
    }

    private static void save(Connection conn) throws SQLException {
        final String insertSql = "insert into member(member_id, money) values (?, ?)";
        PreparedStatement statement = conn.prepareStatement(insertSql);
        statement.setString(1, "memberA");
        statement.setInt(2, 10000);
        statement.executeUpdate();
        conn.commit();
        statement.close();
    }
}
