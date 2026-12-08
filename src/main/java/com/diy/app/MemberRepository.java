package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

@Component
public class MemberRepository {

    private final DataSource dataSource;

    public MemberRepository(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Member findById(final String memberId) throws SQLException {

        final String sql = "SELECT member_id, money FROM member WHERE member_id = ?";

        Connection con = null;
        PreparedStatement psm = null;
        ResultSet rs = null;

        try {
            con = dataSource.getConnection();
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
            close(con, psm, rs);
        }
    }

    public int save(final Member member) throws SQLException {

        final String sql = "INSERT INTO member(member_id, money) VALUES (?, ?)";

        Connection con = null;
        PreparedStatement psm = null;

        try {
            con = dataSource.getConnection();
            psm = con.prepareStatement(sql);
            psm.setString(1, member.getMemberId());
            psm.setInt(2, member.getMoney());

            return psm.executeUpdate();
        } finally {
            close(con, psm, null);
        }
    }

    public int update(final String memberId, final int money) throws SQLException {

        final String sql = "UPDATE member SET money = ? WHERE member_id = ?";

        Connection con = null;
        PreparedStatement psm = null;

        try {
            con = dataSource.getConnection();
            psm = con.prepareStatement(sql);
            psm.setInt(1, money);
            psm.setString(2, memberId);

            return psm.executeUpdate();
        } finally {
            close(con, psm, null);
        }
    }

    public int delete(final String memberId) throws SQLException {

        final String sql = "DELETE FROM member WHERE member_id = ?";

        Connection con = null;
        PreparedStatement psm = null;

        try {
            con = dataSource.getConnection();
            psm = con.prepareStatement(sql);
            psm.setString(1, memberId);

            return psm.executeUpdate();
        } finally {
            close(con, psm, null);
        }
    }

    private void close(final Connection con, final Statement stmt, final ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.out.println("rs close error => " + e.getMessage());
            }
        }
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.out.println("stmt close error => " + e.getMessage());
            }
        }
        if (con != null) {
            try {
                con.close();
            } catch (SQLException e) {
                System.out.println("con close error => " + e.getMessage());
            }
        }
    }
}
