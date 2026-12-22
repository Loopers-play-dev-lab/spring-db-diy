package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JdbcTemplate;

import java.util.Optional;

@Component
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(final Member member) {
        final String sql = "insert into member(member_id, money) values(?,?)";
        jdbcTemplate.update(sql, member.getMemberId(), member.getMoney());
    }

    public Optional<Member> findById(final String memberId) {
        final String sql = "select * from member where member_id = ?";
        return Optional.ofNullable(jdbcTemplate.queryForObject(
                sql,
                (rs) -> new Member(rs.getString("member_id"),
                        rs.getInt("money")), memberId));
    }

    public int update(int money, String memberId) {
        final String sql = "update member set money = ? where member_id = ?";
        return jdbcTemplate.update(sql, money, memberId);

    }

    public int delete(final String memberId) {
        final String sql = "delete from member where member_id = ?";
        return jdbcTemplate.update(sql, memberId);
    }
}


