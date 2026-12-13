package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.jdbc.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Component
public class MemberRepository {
    private static final String INSERT_SQL = "insert into member (member_id, money) values (?, ?)";
    private static final String SELECT_BY_ID_SQL = "select member_id, money from member where member_id = ?";
    private static final String UPDATE_SQL = "update member set money = ? where member_id = ?";
    private static final String DELETE_SQL = "delete from member where member_id = ?";

    private final DataSource dataSource;

    public MemberRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Member save(Member member) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {
            @Override
            protected String createQuery() {
                return INSERT_SQL;
            }

            @Override
            protected void setValues(Member member, PreparedStatement ps) throws SQLException {
                ps.setString(1, member.getMemberId());
                ps.setInt(2, member.getMoney());
            }
        };
        jdbcTemplate.update(member);

        return member;
    }

    public Optional<Member> findById(String memberId) {
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setString(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Member(rs.getString("member_id"), rs.getInt("money")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find member ID: " + memberId, e);
        }
    }

    public void update(Member member) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {
            @Override
            protected String createQuery() {
                return UPDATE_SQL;
            }

            @Override
            protected void setValues(Member member, PreparedStatement ps) throws SQLException {
                ps.setInt(1, member.getMoney());
                ps.setString(2, member.getMemberId());
            }
        };

        if (jdbcTemplate.update(member) == 0) {
            throw new DataAccessException("No member to update with ID: " + member.getMemberId());
        }
    }

    public void delete(String memberId) {
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(DELETE_SQL)) {
            ps.setString(1, memberId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete member ID: " + memberId, e);
        }
    }
}
