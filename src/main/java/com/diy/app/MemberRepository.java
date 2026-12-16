package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.template.JdbcTemplate;
import com.diy.framework.jdbc.template.NamedJdbcTemplate;

import java.sql.SQLException;
import java.util.Map;

@Component
public class MemberRepository {

    private final NamedJdbcTemplate jdbcTemplate;

    public MemberRepository(final NamedJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(final Member member) throws SQLException {
        final String sql = "INSERT INTO member(member_id, money) VALUES (:memberId, :money)";

        jdbcTemplate.update(sql, Map.of("memberId", member.getMemberId(), "money", member.getMoney()));
    }

    public Member findById(final String memberId) throws SQLException {
        final String sql = "SELECT * FROM member WHERE member_id = :memberId";
        return jdbcTemplate.queryForObject(sql, Map.of("memberId", memberId), (resultSet) ->
                new Member(
                        resultSet.getString("member_id"),
                        resultSet.getInt("money")
                ));
    }

    public void update(final String memberId, final int money) throws SQLException {
        final String sql = "UPDATE member SET money = :money WHERE member_id = :memberId";
        jdbcTemplate.update(sql, Map.of("money", money, "memberId", memberId));
    }

    public void delete(final String memberId) throws SQLException {
        final String sql = "DELETE FROM member WHERE member_id = :memberId";
        jdbcTemplate.update(sql, Map.of("memberId", memberId));
    }
}
