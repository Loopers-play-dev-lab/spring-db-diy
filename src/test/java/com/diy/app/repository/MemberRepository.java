package com.diy.app.repository;

import com.diy.app.Member;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MemberRepository {
  public void save(Connection con, Member member) throws SQLException {
    final String sql = "insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")";

    con.createStatement().execute(sql);
    con.commit();
    con.close();
  }
  public Member findById(Connection con, String memberId) throws SQLException {
    String sql = "select member_id, money from member where member_id = ?";
    try (PreparedStatement pstmt = con.preparedStatement(sql)) {
      pstmt.setString(1, memberId);
      try (ResultSet rs = pstmt.executeQuery()) {
        if(rs.next()) {
          return new Member(
            rs.getString("member_id"),
            rs.getInt("money")
          );
        }
        return null;
      }
    }
  }
  public void update(Connection con, String memberId, int money) throws SQLException {
    String sql = "update member set money = ? where member_id = ?";
    try (PreparedStatement pstmt = con.preparedStatement(sql)) {
      pstmt.setInt(1, money);
      pstmt.setString(2, memberId);
      pstmt.executeUpdate();
    }
  }
  public void delete(Connection con, String memberId) throws SQLException {
    String sql = "delete from member where member_id = ?";
    try (PreparedStatement pstmt = con.preparedStatement(sql)){
      pstmt.setString(1, memberId);
      pstmt.executeUpdate();
    }
  }
}