package com.diy.app;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.RowMapper;
import com.diy.framework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.datasource.DataSource;

@Component
public class MemberRepository {

	private static final RowMapper<Member> MEMBER_ROW_MAPPER =
		rs -> new Member(rs.getString("member_id"), rs.getInt("money"));

	private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

	public MemberRepository(final DataSource dataSource) {
		this.namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
	}

	public void save(final Member member) {
		final String sql = "insert into member(member_id, money) values (:memberId, :money)";

		namedParameterJdbcTemplate.update(sql, Map.of("memberId", member.getMemberId(), "money", member.getMoney()));
	}

	public Optional<Member> findById(final String memberId) {
		final String sql = "select member_id, money from member where member_id = :memberId";

		final List<Member> members =
			namedParameterJdbcTemplate.query(sql, Map.of("memberId", memberId), MEMBER_ROW_MAPPER);

		return members.stream().findFirst();
	}

	public boolean update(final Member member) {
		final String sql = "update member set money = :money where member_id = :memberId";

		final int count = namedParameterJdbcTemplate.update(
			sql, Map.of("money", member.getMoney(), "memberId", member.getMemberId()));

		return count > 0;
	}

	public boolean delete(final Member member) {
		final String sql = "delete from member where member_id = :memberId";

		final int count = namedParameterJdbcTemplate.update(sql, Map.of("memberId", member.getMemberId()));

		return count > 0;
	}
}
