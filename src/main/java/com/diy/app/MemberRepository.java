package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Component
public class MemberRepository {
    private static final String INSERT_SQL = "insert into member (member_id, money) values (?, ?)";
    private static final String SELECT_SQL = "select member_id, money from member";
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
            protected void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, member.getMemberId());
                ps.setInt(2, member.getMoney());
            }
        };
        jdbcTemplate.update(INSERT_SQL);

        return member;
    }

    public List<Member> findAll() {
        try (Connection conn = dataSource.getConnection();
            PreparedStatement ps = conn.prepareStatement(SELECT_SQL);
            ResultSet rs = ps.executeQuery()) {
            List<Member> result = new ArrayList<>();
            while (rs.next()) {
                Member member = new Member(rs.getString("member_id"), rs.getInt("money"));
                result.add(member);
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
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
            protected void setValues(PreparedStatement ps) throws SQLException {
                ps.setInt(1, member.getMoney());
                ps.setString(2, member.getMemberId());
            }
        };

        int affectedRow = jdbcTemplate.update(UPDATE_SQL);

        if (affectedRow == 0) {
            throw new DataAccessException("No member to update with ID: " + member.getMemberId());
        }
    }

    public void delete(String memberId) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {
            @Override
            protected void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, memberId);
            }
        };
        jdbcTemplate.update(DELETE_SQL);
    }
}
