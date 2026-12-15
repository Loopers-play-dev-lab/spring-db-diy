package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.JdbcTemplate;

@Component
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;
    private final MemberRowMapper memberRowMapper = new MemberRowMapper();

    public MemberRepository(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Member findById(final String memberId) {
        final String sql = "SELECT member_id, money FROM member WHERE member_id = ?";

        return jdbcTemplate.queryForObject(sql, memberRowMapper, memberId);
    }

    public int save(final Member member) {
        final String sql = "INSERT INTO member(member_id, money) VALUES (?, ?)";

        return jdbcTemplate.update(sql, member.getMemberId(), member.getMoney());
    }

    public int update(final String memberId, final int money) {
        final String sql = "UPDATE member SET money = ? WHERE member_id = ?";

        return jdbcTemplate.update(sql, money, memberId);
    }

    public int delete(final String memberId) {
        final String sql = "DELETE FROM member WHERE member_id = ?";

        return jdbcTemplate.update(sql, memberId);
    }
}
