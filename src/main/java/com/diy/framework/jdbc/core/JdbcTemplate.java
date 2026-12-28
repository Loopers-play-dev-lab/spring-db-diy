package com.diy.framework.jdbc.core;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.diy.framework.dao.DataAccessException;
import com.diy.framework.dao.IncorrectResultSizeDataAccessException;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

public class JdbcTemplate {

	private final DataSource dataSource;

	public JdbcTemplate(final DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public int update(final String sql, final Object... args) {
		return executeUpdate(con -> con.prepareStatement(sql), args);
	}

	public <T> List<T> query(final String sql, final RowMapper<T> rowMapper, final Object... args) {
		return executeQuery(con -> con.prepareStatement(sql), rowMapper, args);
	}

	public <T> T queryForObject(final String sql, final RowMapper<T> rowMapper, final Object... args) {
		final List<T> results = query(sql, rowMapper, args);
		if (results.size() != 1) {
			throw new IncorrectResultSizeDataAccessException(1, results.size());
		}
		return results.get(0);
	}

	private int executeUpdate(final PreparedStatementCreator psc, final Object... args) {
		final Connection boundConnection = TransactionSynchronizationManager.getConnection();
		try {
			final Connection con = boundConnection != null ? boundConnection : dataSource.getConnection();
			try (PreparedStatement pstmt = psc.createPreparedStatement(con)) {
				setArgs(pstmt, args);
				final int count = pstmt.executeUpdate();
				if (con != boundConnection) {
					con.commit();
				}
				return count;
			} finally {
				if (con != boundConnection) {
					con.close();
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException(e);
		}
	}

	private <T> List<T> executeQuery(final PreparedStatementCreator psc, final RowMapper<T> rowMapper,
		final Object... args) {
		final Connection boundConnection = TransactionSynchronizationManager.getConnection();
		try {
			final Connection con = boundConnection != null ? boundConnection : dataSource.getConnection();
			try (PreparedStatement pstmt = psc.createPreparedStatement(con)) {
				setArgs(pstmt, args);
				try (ResultSet rs = pstmt.executeQuery()) {
					final List<T> results = new ArrayList<>();
					while (rs.next()) {
						results.add(rowMapper.mapRow(rs));
					}
					return results;
				}
			} finally {
				if (con != boundConnection) {
					con.close();
				}
			}
		} catch (SQLException e) {
			throw new DataAccessException(e);
		}
	}

	private void setArgs(final PreparedStatement pstmt, final Object[] args) throws SQLException {
		for (int i = 0; i < args.length; i++) {
			pstmt.setObject(i + 1, args[i]);
		}
	}
}
