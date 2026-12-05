package com.diy.app;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;

public class MemberRepository {

	public void save(final Connection con, final Member member) throws SQLException {
		final String sql = "insert into member(member_id, money) values ('" + member.getMemberId() + "', " + member.getMoney() + ")";

		try (con; Statement stmt = con.createStatement()) {
			stmt.execute(sql);
			con.commit();
		}
	}

	public Optional<Member> findById(final Connection con, final String memberId) throws SQLException {
		final String sql = "select member_id, money from member where member_id = '" + memberId + "'";

		try (con; Statement stmt = con.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
			if (rs.next()) {
				return Optional.of(new Member(rs.getString("member_id"), rs.getInt("money")));
			}
			return Optional.empty();
		}
	}

	public boolean update(final Connection con, final Member member) throws SQLException {
		final String sql = "update member set money = " + member.getMoney() + " where member_id = '" + member.getMemberId() + "'";

		try (con; Statement stmt = con.createStatement()) {
			final int count = stmt.executeUpdate(sql);
			con.commit();
			return count > 0;
		}
	}

	public boolean delete(final Connection con, final Member member) throws SQLException {
		final String sql = "delete from member where member_id = '" + member.getMemberId() + "'";

		try (con; Statement stmt = con.createStatement()) {
			final int count = stmt.executeUpdate(sql);
			con.commit();
			return count > 0;
		}
	}
}
