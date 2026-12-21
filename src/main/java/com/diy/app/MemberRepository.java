package com.diy.app;

import java.sql.SQLException;
import java.util.Map;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.RowMapper;

@Component
public class MemberRepository {
	private static final RowMapper<Member> MEMBER_ROW_MAPPER =
		resultSet -> new Member(resultSet.getString("member_id"), resultSet.getInt("money"));

	private final NamedParameterJdbcTemplate jdbcTemplate;

	public MemberRepository(final NamedParameterJdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public void save(final Member member) throws SQLException{
		final String sql = "insert into member(member_id, money) values(:memberId, :money)";
		jdbcTemplate.update(sql, Map.of("memberId",member.getMemberId(), "money",member.getMoney()));
	}

	public Member stateFindById(final String memberId) throws SQLException{
		final String sql = "select member_id, money from member where member_id = '" + memberId + "'";
		return jdbcTemplate.queryForObject(sql, Map.of("memberId",memberId), MEMBER_ROW_MAPPER);
	}

	public Member findById(final String memberId) throws SQLException {
		final String sql = "select member_id, money from member where member_id = :memberId";

		return jdbcTemplate.queryForObject(sql,Map.of("memberId",memberId), MEMBER_ROW_MAPPER);
	}

	public void update( final String memberId, final int money) throws SQLException {
		final String sql = "update member set money = :money where member_id = :memberId";
		jdbcTemplate.update(sql, Map.of("money",money,"memberId",memberId));
	}

	public void update(final Member member) throws SQLException {
		this.update(member.getMemberId(), member.getMoney());
	}

	public void delete( final String memberId) throws SQLException {
		final String sql = "delete from member where member_id = :memberId";
		jdbcTemplate.update(sql, Map.of("memberId", memberId));
	}
}
