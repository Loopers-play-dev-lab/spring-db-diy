package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.NamedParameterJdbcTemplate;

import java.util.Map;
import java.util.Optional;

@Component
public class MemberRepository2 {

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public MemberRepository2(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }


    public void save(final Member member) {
        final String sql = "insert into member(member_id, money) values(:memberId, :money)";
        namedParameterJdbcTemplate.update(sql, Map.of("memberId", member.getMemberId(), "money", member.getMoney()));

    }

    public Optional<Member> findById(final String memberId) {
        final String sql = "select * from member where member_id = :memberId";
        return Optional.ofNullable(namedParameterJdbcTemplate.queryForObject(sql, Map.of("memberId", memberId),
                (rs) -> new Member(rs.getString("member_id"), rs.getInt("money"))));
    }

    public int update(int money, String memberId) {
        final String sql = "update member set money = :money where member_id = :memberId";
        return namedParameterJdbcTemplate.update(sql, Map.of("memberId", memberId, "money", money));
    }

    public int delete(final String memberId) {
        final String sql = "delete from member where member_id = :memberId";
        return namedParameterJdbcTemplate.update(sql, Map.of("memberId", memberId));
    }
}


