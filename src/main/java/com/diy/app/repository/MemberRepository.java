package com.diy.app.repository;

import com.diy.app.domain.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.SQLException;
import java.util.Map;


@Slf4j
@RequiredArgsConstructor
@Component
public class MemberRepository {


    private final NamedParameterJdbcTemplate jdbcTemplate;
    private final RowMapper<Member> memberRowMapper = ((rs, rowNum) ->
        new Member(rs.getString("member_id"), rs.getInt("money")));

    public Member save(Member member) throws SQLException {
        final String sql = "insert into member (member_id, money) values (:memberId, :money)";

        jdbcTemplate.update(sql, Map.of("memberId", member.getMemberId(), "money", member.getMoney()));

        return member;
    }

    public Member findByMemberId(String memberId) throws SQLException {
        final String sql = "select * from member where member_id = :memberId";

        return jdbcTemplate.queryForObject(sql, Map.of("memberId", memberId), memberRowMapper);
    }

    public void update(String memberId, int money) throws SQLException {
        final String sql = "update member set money = :money where member_id = :memberId";

        jdbcTemplate.update(sql, Map.of("money", money, "memberId", memberId));
    }

    public void delete(String memberId) throws SQLException {
        final String sql = "delete from member where member_id = :memberId";

        jdbcTemplate.update(sql, Map.of("memberId", memberId));
    }

}
