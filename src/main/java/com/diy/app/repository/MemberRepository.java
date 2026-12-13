package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;

import javax.annotation.Nonnull;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;

@Component
public class MemberRepository {

    private final DataSource dataSource;

    public MemberRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member) throws SQLException {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {
            @Override
            String createQuery() {
                return "insert into member(member_id, money) values (?, ?)";
            }

            @Override
            void setParameter(Member member, PreparedStatement ps) throws SQLException {
                ps.setString(1, member.getMemberId());
                ps.setInt(2, member.getMoney());
            }
        };
        jdbcTemplate.save(member);
    }
    
    public Member findById(final String memberId) throws SQLException {
        final String sql = "select member_id, money from member where member_id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Member(rs.getString("member_id"), rs.getInt("money"));
                }
                throw new NoSuchElementException("member not found: " + memberId);
            }
        }
    }

    public int update(final Member member) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, member.getMoney());
            ps.setString(2, member.getMemberId());
            return ps.executeUpdate();
        }
    }

    public int delete(final String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, memberId);
            return ps.executeUpdate();
        }
    }
}
