package com.diy.app;

import java.util.List;
import java.util.Optional;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import com.diy.framework.jdbc.datasource.DataSource;

@Component
public class MemberRepository {

	private static final RowMapper<Member> MEMBER_ROW_MAPPER =
		rs -> new Member(rs.getString("member_id"), rs.getInt("money"));

	private final JdbcTemplate jdbcTemplate;

	public MemberRepository(final DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public void save(final Member member) {
		final String sql = "insert into member(member_id, money) values (?, ?)";

		jdbcTemplate.update(sql, member.getMemberId(), member.getMoney());
	}

	public Optional<Member> findById(final String memberId) {
		final String sql = "select member_id, money from member where member_id = ?";

		final List<Member> members = jdbcTemplate.query(sql, MEMBER_ROW_MAPPER, memberId);

		return members.stream().findFirst();
	}

	public boolean update(final Member member) {
		final String sql = "update member set money = ? where member_id = ?";

		final int count = jdbcTemplate.update(sql, member.getMoney(), member.getMemberId());

		return count > 0;
	}

	public boolean delete(final Member member) {
		final String sql = "delete from member where member_id = ?";

		final int count = jdbcTemplate.update(sql, member.getMemberId());

		return count > 0;
	}
}
