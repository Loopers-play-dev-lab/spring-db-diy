package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.datasource.RowMapper;

import java.sql.SQLException;
import java.util.List;

@Component
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(final Member member) throws SQLException {
        jdbcTemplate.update("insert into member(member_id, money) values (?, ?)", member.getMemberId(), member.getMoney());
    }

    public Member findById(final String memberId) throws SQLException {
        RowMapper rowMapper = (RowMapper<Member>) rs -> new Member(rs.getString("member_id"), rs.getInt("money"));
        return (Member) jdbcTemplate.queryForObject("select member_id, money from member where member_id = ?", rowMapper, memberId);
    }

    public void update(final Member member) throws SQLException {
        jdbcTemplate.update("update member set money = ? where member_id = ?", member.getMoney(), member.getMemberId());
    }

    public void delete(final String memberId) throws SQLException {
        jdbcTemplate.update("delete from member where member_id = ?", memberId);
    }

    public List<Member> findAll() throws SQLException {
        RowMapper rowMapper = (RowMapper<Member>) rs -> new Member(rs.getString("member_id"), rs.getInt("money"));
        return jdbcTemplate.query("select * from member", rowMapper);
    }
}
