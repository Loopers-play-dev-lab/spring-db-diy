package com.diy.app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;

@Component
public class MemberRepository {

	private final DataSource dataSource;

	public MemberRepository(final DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public void save(final Member member) throws SQLException {
		final String sql = "insert into member(member_id, money) values (?, ?)";

		try (Connection con = dataSource.getConnection(); PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, member.getMemberId());
			pstmt.setInt(2, member.getMoney());
			pstmt.executeUpdate();
			con.commit();
		}
	}

	public Optional<Member> findById(final String memberId) throws SQLException {
		final String sql = "select member_id, money from member where member_id = ?";

		try (Connection con = dataSource.getConnection(); PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, memberId);

			try (ResultSet rs = pstmt.executeQuery()) {
				if (rs.next()) {
					return Optional.of(new Member(rs.getString("member_id"), rs.getInt("money")));
				}
				return Optional.empty();
			}
		}
	}

	public boolean update(final Member member) throws SQLException {
		final String sql = "update member set money = ? where member_id = ?";

		try (Connection con = dataSource.getConnection(); PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setInt(1, member.getMoney());
			pstmt.setString(2, member.getMemberId());
			final int count = pstmt.executeUpdate();
			con.commit();
			return count > 0;
		}
	}

	public boolean delete(final Member member) throws SQLException {
		final String sql = "delete from member where member_id = ?";

		try (Connection con = dataSource.getConnection(); PreparedStatement pstmt = con.prepareStatement(sql)) {
			pstmt.setString(1, member.getMemberId());
			final int count = pstmt.executeUpdate();
			con.commit();
			return count > 0;
		}
	}
}
