package com.diy.app;

import org.junit.jupiter.api.Test;


import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;


class ConnectionPracticeTest {
   
   @Test
   void insertAndFind() throws SQLException {

      String insertSql = "insert into member(member_id, money) values (?, ?)";
      String selectSql = "select money from member where member_id = ?";
      
      Connection connection = DriverManager.getConnection(
        ConnectionConst.H2_URL,
        ConnectionConst.H2_USERNAME,
        ConnectionConst.H2_PASSWORD
      )



      PreparedStatement pstmt = connection.preparedStatement(insertSql);
      // TODO: PreparedStatementsms ? 위치에 따라 인덱스를 지정해야 한다.
      pstmt.setString(1, "memberA");
      pstmt.setInt(2, 10000);

      pstmt.executeUpdate();


      PreparedStatement selectPstmt = connection.preparedStatement(selectSql);
      selectPstmt.setString(1, "memberA");

      ResultSet rs = selectPstmt.executeQuery();

      if(rs.next()) {
         int money = rs.getInt("money");
         System.out.println("money : " + money);
      }
      // TODO: 자원 정리 방식 개선
      rs.close();
      selectPstmt.close();
      pstmt.close();
      connection.close();
    


   }

}