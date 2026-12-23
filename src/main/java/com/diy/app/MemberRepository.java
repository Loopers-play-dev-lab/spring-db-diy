package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.RowMapper;

import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class MemberRepository {
    private static final RowMapper<Member> MEMBER_MAPPER = rs -> new Member(rs.getString("member_id"), rs.getInt("money"));

    private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

    public MemberRepository(NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
        this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
    }

    public void save(final Member member) throws SQLException {
        namedParameterJdbcTemplate.update("insert into member (member_id, money) values (:memberId, :money)", toParams(member));
    }

    public Optional<Member> findById(final String memberId) throws SQLException {
        return namedParameterJdbcTemplate.queryForObject("select * from member where member_id = :memberId", Collections.singletonMap("memberId", memberId), MEMBER_MAPPER);
    }

    public int update(final Member member) throws SQLException {
        return namedParameterJdbcTemplate.update("update member set money = :money where member_id = :memberId", toParams(member));
    }

    public void delete(final String memberId) throws SQLException {
        namedParameterJdbcTemplate.update("delete from member where member_id = :memberId", Collections.singletonMap("memberId", memberId));
    }

    private static Map<String, Object> toParams(Member member) {
        Map<String, Object> params = new HashMap<>();
        params.put("memberId", member.getMemberId());
        params.put("money", member.getMoney());
        return params;
    }
}
