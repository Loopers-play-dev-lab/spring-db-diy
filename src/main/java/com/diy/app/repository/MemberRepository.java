package com.diy.app.repository;

import com.diy.app.Member;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;

public class MemberRepository {

    public void save(final Connection con, final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, member.getMemberId());
            ps.setInt(2, member.getMoney());
            ps.executeUpdate();
        }
    }

    public Member findById(final Connection con, final String memberId) throws SQLException {
        final String sql = "select member_id, money from member where member_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Member(rs.getString("member_id"), rs.getInt("money"));
                }
                throw new NoSuchElementException("member not found: " + memberId);
            }
        }
    }

    public int update(final Connection con, final Member member) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, member.getMoney());
            ps.setString(2, member.getMemberId());
            return ps.executeUpdate();
        }
    }

    public int delete(final Connection con, final String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);
            return ps.executeUpdate();
        }
    }
}
