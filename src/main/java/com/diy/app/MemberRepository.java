package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.PreparedStatementSetter;
import com.diy.framework.jdbc.RowMapper;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        PreparedStatementSetter pss = new PreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, member.getMemberId());
                ps.setInt(2, member.getMoney());
            }
        };
        jdbcTemplate.update(INSERT_SQL, pss);

        return member;
    }

    public List<Member> findAll() {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        PreparedStatementSetter pss = new PreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps) throws SQLException {}
        };
        RowMapper<Member> rowMapper = new RowMapper<>() {
            @Override
            public Member mapRow(ResultSet rs) throws SQLException {
                return new Member(rs.getString("member_id"), rs.getInt("money"));
            }
        };
        return jdbcTemplate.query(SELECT_SQL, pss, rowMapper);
    }

    public Optional<Member> findById(String memberId) {
        JdbcTemplate selectTemplate = new JdbcTemplate(dataSource);
        PreparedStatementSetter pss = new PreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, memberId);
            }
        };
        RowMapper<Member> rowMapper = new RowMapper<>() {
            @Override
            public Member mapRow(ResultSet rs) throws SQLException {
                return new Member(rs.getString("member_id"), rs.getInt("money"));
            }
        };
        return Optional.ofNullable((Member) selectTemplate.queryForObject(SELECT_BY_ID_SQL, pss, rowMapper));
    }

    public void update(Member member) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        PreparedStatementSetter pss = new PreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setInt(1, member.getMoney());
                ps.setString(2, member.getMemberId());
            }
        };
        int affectedRow = jdbcTemplate.update(UPDATE_SQL, pss);
        if (affectedRow == 0) {
            throw new DataAccessException("No member to update with ID: " + member.getMemberId());
        }
    }

    public void delete(String memberId) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        PreparedStatementSetter pss = new PreparedStatementSetter() {
            @Override
            public void setValues(PreparedStatement ps) throws SQLException {
                ps.setString(1, memberId);
            }
        };
        jdbcTemplate.update(DELETE_SQL, pss);
    }
}
