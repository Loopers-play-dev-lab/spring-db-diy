package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;

import java.util.Map;

@Component
public class MemberRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final MemberRowMapper memberRowMapper = new MemberRowMapper();

    public MemberRepository(final NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Member findById(final String memberId) {
        final String sql = "SELECT member_id, money FROM member WHERE member_id = :memberId";

        return jdbcTemplate.queryForObject(sql, Map.of("memberId", memberId), memberRowMapper);
    }

    public int save(final Member member) {
        final String sql = "INSERT INTO member(member_id, money) VALUES (:memberId, :money)";

        return jdbcTemplate.update(sql, Map.of("memberId", member.getMemberId(), "money", member.getMoney()));
    }

    public int update(final String memberId, final int money) {
        final String sql = "UPDATE member SET money = :money WHERE member_id = :memberId";

        return jdbcTemplate.update(sql, Map.of("money", money, "memberId", memberId));
    }

    public int delete(final String memberId) {
        final String sql = "DELETE FROM member WHERE member_id = :memberId";

        return jdbcTemplate.update(sql, Map.of("memberId", memberId));
    }
}
