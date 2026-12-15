package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.jdbc.JdbcTemplate;
import java.util.List;
import java.util.Optional;

@Component
public class MemberRepository {
    private static final String INSERT_SQL = "insert into member (member_id, money) values (?, ?)";
    private static final String SELECT_SQL = "select member_id, money from member";
    private static final String SELECT_BY_ID_SQL = "select member_id, money from member where member_id = ?";
    private static final String UPDATE_SQL = "update member set money = ? where member_id = ?";
    private static final String DELETE_SQL = "delete from member where member_id = ?";

    private final JdbcTemplate jdbcTemplate;

    public MemberRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Member save(Member member) {
        jdbcTemplate.update(INSERT_SQL, member.getMemberId(), member.getMoney());
        return member;
    }

    public List<Member> findAll() {
        return jdbcTemplate.query(SELECT_SQL, rs -> new Member(rs.getString("member_id"), rs.getInt("money")));
    }

    public Optional<Member> findById(String memberId) {
        return Optional.ofNullable(jdbcTemplate.queryForObject(
                SELECT_BY_ID_SQL, rs -> new Member(rs.getString("member_id"), rs.getInt("money")), memberId));
    }

    public void update(Member member) {
        int affectedRow = jdbcTemplate.update(UPDATE_SQL, member.getMoney(), member.getMemberId());
        if (affectedRow == 0) {
            throw new DataAccessException("No member to update with ID: " + member.getMemberId());
        }
    }

    public void delete(String memberId) {
        jdbcTemplate.update(DELETE_SQL, memberId);
    }
}
