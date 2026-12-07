package com.diy.framework.context.framework.jdbc.connection;


import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.annotation.Autowired;
import com.diy.framework.jdbc.connection.ConnectionConst;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import java.sql.*;

public class ConnectionPracticeTest {

    @Test
    void insertAndFind() throws SQLException {
        Connection connection = null;
        PreparedStatement insertPsmt = null;
        PreparedStatement selectPsmt = null;
        ResultSet rs = null;
        // TODO
        try{
            connection = DriverManager.getConnection(ConnectionConst.H2_URL, ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD);

            String insertSql = "insert into member(member_id, money) values (?, ?)";
            insertPsmt = connection.prepareStatement(insertSql);
            insertPsmt.setString(1 , "memberA");
            insertPsmt.setInt(2,10000);
            insertPsmt.executeUpdate();

            String selectSql = "select money from member where member_id = ?";
            selectPsmt = connection.prepareStatement(selectSql);
            selectPsmt.setString(1,"memberA");
            rs  = selectPsmt.executeQuery();

            assertThat(rs.next()).isTrue();
            int money = rs.getInt("money");
            System.out.println("money = " + money);
            assertThat(money).isEqualTo(10000);

        }finally {
            if(rs!=null){
                try {
                    rs.close();
                }catch (SQLException e) {
                    System.out.println("rs close 실패: " + e.getMessage());
                }
            }
            if(selectPsmt!=null){
                try {
                    selectPsmt.close();
                }catch (SQLException e) {
                    System.out.println("selectPsmt close 실패: " + e.getMessage());
                }
            }
            if(insertPsmt!=null){
                try {
                    insertPsmt.close();
                }catch (SQLException e) {
                    System.out.println("insertPsmt close 실패: " + e.getMessage());
                }

            }
            if(connection!=null){
                try {
                    connection.close();
                }catch (SQLException e) {
                    System.out.println("connection close 실패: " + e.getMessage());
                }

            }
        }

    }

}
