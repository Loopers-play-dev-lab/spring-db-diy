package com.diy.app.repository;

import com.diy.app.domain.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.PreparedStatement;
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

        jdbcTemplate.update(con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1, member.getMemberId());
            pstmt.setInt(2, member.getMoney());
            return pstmt;
        });

        return member;
    }

    public Member findByMemberId(String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";

        return jdbcTemplate.queryForObject(con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1, memberId);
            return pstmt;
        }, memberRowMapper);
    }

    public void update(String memberId, int money) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";

        jdbcTemplate.update(con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, money);
            pstmt.setString(2, memberId);
            return pstmt;
        });
    }

    public void delete(String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";

        jdbcTemplate.update(con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1, memberId);
            return pstmt;
        });
    }

}
