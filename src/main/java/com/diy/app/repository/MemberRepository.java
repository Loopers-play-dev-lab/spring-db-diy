package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.JdbcTemplate;

import java.sql.SQLException;
import java.util.List;

@Component
public class MemberRepository {

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Member member) throws SQLException {
        jdbcTemplate.update(
                "insert into member(member_id, money) values (?, ?)",
                member.getMemberId(),
                member.getMoney()
        );
    }

    public Member findById(String memberId) throws SQLException {
        List<Member> members = jdbcTemplate.query(
                "select member_id, money from member where member_id = ?",
                rs -> new Member(rs.getString("member_id"), rs.getInt("money")),
                memberId
        );

        return members.isEmpty() ? null : members.get(0);
    }

    public void update(String memberId, int money) throws SQLException {
        jdbcTemplate.update(
                "update member set money = ? where member_id = ?",
                money,
                memberId
        );
    }

    public void delete(String memberId) throws SQLException {
        jdbcTemplate.update(
                "delete from member where member_id = ?",
                memberId
        );
    }
}
