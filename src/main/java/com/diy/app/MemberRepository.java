package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.template.JdbcTemplate;

import java.sql.SQLException;

@Component
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(final Member member) throws SQLException {
        final String sql = "INSERT INTO member(member_id, money) VALUES (?, ?)";

        jdbcTemplate.update(sql, member.getMemberId(), member.getMoney());
    }

    public Member findById(final String memberId) throws SQLException {
        final String sql = "SELECT * FROM member WHERE member_id = ?";
        return jdbcTemplate.queryForObject(sql, (resultSet) ->
                        new Member(
                                resultSet.getString("member_id"),
                                resultSet.getInt("money")
                        )
                , memberId);
    }

    public void update(final String memberId, final int money) throws SQLException {
        final String sql = "UPDATE member SET money = ? WHERE member_id = ?";
        jdbcTemplate.update(sql, money, memberId);
    }

    public void delete(final String memberId) throws SQLException {
        final String sql = "DELETE FROM member WHERE member_id = ?";
        jdbcTemplate.update(sql, memberId);
    }
}
