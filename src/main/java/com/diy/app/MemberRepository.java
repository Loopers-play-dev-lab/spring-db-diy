package com.diy.app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MemberRepository {

    public Member findById(final Connection con, final String memberId) throws SQLException {

        final String sql = "SELECT member_id, money FROM member WHERE member_id = ?";

        PreparedStatement psm = null;
        ResultSet rs = null;

        try {
            psm = con.prepareStatement(sql);
            psm.setString(1, memberId);

            rs = psm.executeQuery();
            Member member = new Member();

            if (rs.next()) {
                member.setMemberId(rs.getString("member_id"));
                member.setMoney(rs.getInt("money"));
            }
            return member;

        } finally {
            if (rs != null) {
                try {
                    rs.close();
                } catch (SQLException e) {
                    System.out.println("rs close error => " + e.getMessage());
                }
            }
            if (psm != null) {
                try {
                    psm.close();
                } catch (SQLException e) {
                    System.out.println("psm close error => " + e.getMessage());
                }
            }
        }
    }

    public int save(final Connection con, final Member member) throws SQLException {

        final String sql = "INSERT INTO member(member_id, money) VALUES (?, ?)";

        PreparedStatement psm = null;

        try {
            psm = con.prepareStatement(sql);
            psm.setString(1, member.getMemberId());
            psm.setInt(2, member.getMoney());

            return psm.executeUpdate();
        } finally {
            if (psm != null) {
                try {
                    psm.close();
                } catch (SQLException e) {
                    System.out.println("psm close error => " + e.getMessage());
                }
            }
        }
    }

    public int update(final Connection con, final String memberId, final int money) throws SQLException {

        final String sql = "UPDATE member SET money = ? WHERE member_id = ?";

        PreparedStatement psm = null;

        try {
            psm = con.prepareStatement(sql);
            psm.setInt(1, money);
            psm.setString(2, memberId);

            return psm.executeUpdate();
        } finally {
            if (psm != null) {
                try {
                    psm.close();
                } catch (SQLException e) {
                    System.out.println("psm close error => " + e.getMessage());
                }
            }
        }
    }

    public int delete(final Connection con, final String memberId) throws SQLException {

        final String sql = "DELETE FROM member WHERE member_id = ?";

        PreparedStatement psm = null;

        try {
            psm = con.prepareStatement(sql);
            psm.setString(1, memberId);

            return psm.executeUpdate();
        } finally {
            if (psm != null) {
                try {
                    psm.close();
                } catch (SQLException e) {
                    System.out.println("psm close error => " + e.getMessage());
                }
            }
        }
    }
}
