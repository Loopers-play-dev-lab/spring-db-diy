package com.diy.app.repository;

import com.diy.app.domain.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.SQLException;


@Slf4j
@RequiredArgsConstructor
@Component
public class MemberRepository {


    private final JdbcTemplate jdbcTemplate;
    private final RowMapper<Member> memberRowMapper = ((rs, rowNum) ->
        new Member(rs.getString("member_id"), rs.getInt("money")));

    public Member save(Member member) throws SQLException {
        final String sql = "insert into member (member_id, money) values (?, ?)";

        jdbcTemplate.update(sql, member.getMemberId(), member.getMoney());

        return member;
    }

    public Member findByMemberId(String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";

        return jdbcTemplate.queryForObject(sql, memberRowMapper, memberId);
    }

    public void update(String memberId, int money) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";

        jdbcTemplate.update(sql, money, memberId);
    }

    public void delete(String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";

        jdbcTemplate.update(sql, memberId);
    }

}
