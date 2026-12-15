package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class MemberRepository {

    // jdbc
//    private final JdbcTemplate jdbcTemplate;
//
//    public MemberRepository(final JdbcTemplate jdbcTemplate) {
//        this.jdbcTemplate = jdbcTemplate;
//    }

    // namedParameterJdbc
    private final NamedParameterJdbcTemplate jdbcTemplate;

    public MemberRepository(final NamedParameterJdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    // 저장
    public void save(final Member member) throws SQLException {
        // jdbc
//        final String sql = "insert into member(member_id, money) values (?, ?)";
//        jdbcTemplate.update(sql, member.getMemberId(), member.getMoney());

        // namedParameterJdbc
        final String sql = "insert into member(member_id, money) values (:memberId, :money)";
        Map<String, Object> params = new HashMap<>();
        params.put("money", member.getMoney());
        params.put("memberId", member.getMemberId());
        jdbcTemplate.update(sql, params);
    }

    // 단건조회
    public Member findById(final String memberId) throws SQLException {
        // jdbc
//        final String sql = "select member_id, money from member where member_id = ?";
//        return jdbcTemplate.queryForObject(sql, this::mapRow, memberId);

        // namedParameterJdbc
        final String sql = "select member_id, money from member where member_id = :memberId";
        Map<String, Object> params = new HashMap<>();
        params.put("memberId", memberId);
        return jdbcTemplate.queryForObject(sql, params, this::mapRow);
    }


    // 수정
    public void update(final Member member) throws SQLException {
        // jdbc
//        final String sql = "update member set money = ? where member_id = ?";
//        jdbcTemplate.update(sql, member.getMoney(), member.getMemberId());

        // namedParameterJdbc
        final String sql = "update member set money = :money where member_id = :memberId";
        Map<String, Object> params = new HashMap<>();
        params.put("memberId", member.getMemberId());
        params.put("money", member.getMoney());
        jdbcTemplate.update(sql, params);
    }

    // 삭제
    public void delete(final Member member) throws SQLException {
        // jdbc
//        final String sql = "delete from member where member_id = ?";
//        jdbcTemplate.update(sql, member.getMemberId());

        // namedParameterJdbc
        final String sql = "delete from member where member_id = :memberId";
        Map<String, Object> params = new HashMap<>();
        params.put("memberId", member.getMemberId());
        jdbcTemplate.update(sql, params);
    }

    private Member mapRow(ResultSet rs) throws SQLException {
        return new Member(
                rs.getString("member_id")
                , rs.getInt("money")
        );
    }
}
