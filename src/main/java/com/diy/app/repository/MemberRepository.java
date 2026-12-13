package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@Component
public class MemberRepository {

    private final NamedParameterJdbcTemplate jdbcTemplate;

    public MemberRepository(NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(Member member) throws SQLException {
        jdbcTemplate.update(
                "insert into member(member_id, money) values (:memberId, :money)",
                Map.of(
                        "memberId", member.getMemberId(),
                        "money", member.getMoney()
                )
        );
    }

    public Member findById(String memberId) throws SQLException {
        List<Member> members = jdbcTemplate.query(
                "select member_id, money from member where member_id = :memberId",
                Map.of("memberId", memberId),
                rs -> new Member(rs.getString("member_id"), rs.getInt("money"))
        );

        return members.isEmpty() ? null : members.get(0);
    }

    public void update(String memberId, int money) throws SQLException {
        jdbcTemplate.update(
                "update member set money = :money where member_id = :memberId",
                Map.of(
                        "memberId", memberId,
                        "money", money
                )
        );
    }

    public void delete(String memberId) throws SQLException {
        jdbcTemplate.update(
                "delete from member where member_id = :memberId",
                Map.of("memberId", memberId)
        );
    }
}
