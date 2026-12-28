package com.diy.app;

import com.diy.framework.dao.DataAccessException;
import com.diy.framework.jdbc.core.RowMapper;
import com.diy.framework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class NamedParameterJdbcMemberRepository implements MemberRepository {
    private static final String INSERT_SQL = "insert into member (member_id, money) values (:memberId, :money)";
    private static final String SELECT_SQL = "select member_id, money from member";
    private static final String SELECT_BY_ID_SQL = "select member_id, money from member where member_id = :memberId";
    private static final String UPDATE_SQL = "update member set money = :money where member_id = :memberId";
    private static final String DELETE_SQL = "delete from member where member_id = :memberId";

    private static final RowMapper<Member> MEMBER_ROW_MAPPER =
            rs -> new Member(rs.getString("member_id"), rs.getInt("money"));

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public NamedParameterJdbcMemberRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Member save(Member member) {
        jdbcTemplate.update(
                INSERT_SQL,
                Map.of(
                        "memberId", member.getMemberId(),
                        "money", member.getMoney()));
        return member;
    }

    @Override
    public List<Member> findAll() {
        return jdbcTemplate.query(SELECT_SQL, Map.of(), MEMBER_ROW_MAPPER);
    }

    @Override
    public Optional<Member> findById(String memberId) {
        return Optional.ofNullable(
                jdbcTemplate.queryForObject(SELECT_BY_ID_SQL, Map.of("memberId", memberId), MEMBER_ROW_MAPPER));
    }

    @Override
    public void update(Member member) {
        int affectedRows =
                jdbcTemplate.update(UPDATE_SQL, Map.of("memberId", member.getMemberId(), "money", member.getMoney()));
        if (affectedRows == 0) {
            throw new DataAccessException("No member to update with ID: " + member.getMemberId());
        }
    }

    @Override
    public void delete(String memberId) {
        jdbcTemplate.update(DELETE_SQL, Map.of("memberId", memberId));
    }
}
