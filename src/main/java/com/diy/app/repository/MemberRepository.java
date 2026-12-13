package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;

import javax.annotation.Nullable;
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
            void setParameter(PreparedStatement ps) throws SQLException {
                ps.setString(1, member.getMemberId());
                ps.setInt(2, member.getMoney());
            }
        };

        jdbcTemplate.executeUpdate("insert into member(member_id, money) values (?, ?)");
    }

    public Member findById(final String memberId) throws SQLException {
        final String sql = "select member_id, money from member where member_id = ?";

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameter(memberId, ps);

            try (ResultSet rs = ps.executeQuery()) {
                return mapRow(rs);
            }
        }
    }

    public void setParameter(String memberId, PreparedStatement ps) throws SQLException {
        ps.setString(1, memberId);
    }

    @Nullable
    private static Member mapRow(ResultSet rs) throws SQLException {
        if (rs.next()) {
            return new Member(rs.getString("member_id"), rs.getInt("money"));
        }
        return null;
    }

    public void update(final Member member) throws SQLException {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {

            @Override
            void setParameter(PreparedStatement ps) throws SQLException {
                ps.setInt(1, member.getMoney());
                ps.setString(2, member.getMemberId());
            }
        };

        jdbcTemplate.executeUpdate("update member set money = ? where member_id = ?");
    }

    public void delete(final String memberId) throws SQLException {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {

            @Override
            void setParameter(PreparedStatement ps) throws SQLException {
                ps.setString(1, memberId);
            }
        };

        jdbcTemplate.executeUpdate("delete from member where member_id = ?");
    }
}
