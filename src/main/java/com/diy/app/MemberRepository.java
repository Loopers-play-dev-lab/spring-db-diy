package com.diy.app;

import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Component
public class MemberRepository {

    public void save(final Connection conn, final Member member) throws SQLException {
        final String sql = "insert into member (member_id, money) values (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, member.getMemberId());
            ps.setInt(2, member.getMoney());
            ps.executeUpdate();
        }
    }

    public Optional<Member> findById(final Connection conn, final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                return Optional.of(new Member(rs.getString("member_id"), rs.getInt("money")));
            }
        }
    }

    public int update(final Connection conn, final Member member) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, member.getMoney());
            ps.setString(2, member.getMemberId());
            return ps.executeUpdate();
        }
    }

    public void delete(final Connection conn, final String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, memberId);
            ps.executeUpdate();
        }
    }
}
