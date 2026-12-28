package com.diy.app;

import com.diy.framework.dao.DataAccessException;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import java.util.List;
import java.util.Optional;

public class JdbcMemberRepository implements MemberRepository {
    private static final String INSERT_SQL = "insert into member (member_id, money) values (?, ?)";
    private static final String SELECT_SQL = "select member_id, money from member";
    private static final String SELECT_BY_ID_SQL = "select member_id, money from member where member_id = ?";
    private static final String UPDATE_SQL = "update member set money = ? where member_id = ?";
    private static final String DELETE_SQL = "delete from member where member_id = ?";

    private static final RowMapper<Member> MEMBER_ROW_MAPPER =
            rs -> new Member(rs.getString("member_id"), rs.getInt("money"));

    private final JdbcTemplate jdbcTemplate;

    public JdbcMemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Member save(Member member) {
        jdbcTemplate.update(INSERT_SQL, member.getMemberId(), member.getMoney());
        return member;
    }

    @Override
    public List<Member> findAll() {
        return jdbcTemplate.query(SELECT_SQL, MEMBER_ROW_MAPPER);
    }

    @Override
    public Optional<Member> findById(String memberId) {
        return Optional.ofNullable(jdbcTemplate.queryForObject(SELECT_BY_ID_SQL, MEMBER_ROW_MAPPER, memberId));
    }

    @Override
    public void update(Member member) {
        int affectedRows = jdbcTemplate.update(UPDATE_SQL, member.getMoney(), member.getMemberId());
        if (affectedRows == 0) {
            throw new DataAccessException("No member to update with ID: " + member.getMemberId());
        }
    }

    @Override
    public void delete(String memberId) {
        jdbcTemplate.update(DELETE_SQL, memberId);
    }
}
