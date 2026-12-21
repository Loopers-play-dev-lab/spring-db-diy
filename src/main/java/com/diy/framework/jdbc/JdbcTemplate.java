package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcTemplate {
	private final DataSource dataSource;

	public JdbcTemplate(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public int update(final PreparedStatementCreator creator) throws SQLException {
		Connection con = null;
		PreparedStatement statement = null;
		try{
			con = DataSourceUtils.getConnection(dataSource);
			statement = creator.createPreparedStatement(con);
			return statement.executeUpdate();
		}finally{
			if(statement != null){
				try{
					statement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			try{
				DataSourceUtils.releaseConnection(con, dataSource);
			}catch(SQLException e){
				e.printStackTrace();
			}
		}
	}

	public int update(final String sql, final Object... params) throws SQLException {
		return update(preparedStatementCreator(sql, params));
	}

	public <T> List<T> query(final PreparedStatementCreator creator, final RowMapper<T> rowMapper) throws SQLException {
		Connection con = null;
		PreparedStatement statement = null;
		ResultSet rs = null;
		try {
			con = dataSource.getConnection();
			statement = creator.createPreparedStatement(con);
			rs = statement.executeQuery();
			final List<T> result = new ArrayList<>();
			while(rs.next()){
				result.add(rowMapper.mapRow(rs));
			}
			return result;
		}finally{
			if(rs != null){
				try{
					rs.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}

			if(statement != null){
				try{
					statement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}

			try{
				DataSourceUtils.releaseConnection(con, dataSource);
			}catch(SQLException e){
				e.printStackTrace();
			}
		}
	}

	public <T> List<T> query(final String sql, final RowMapper<T> rowMapper, final Object... params) throws SQLException {
		return query(preparedStatementCreator(sql, params), rowMapper);
	}

	public <T> T queryForObject(final String sql, final RowMapper<T> rowMapper, final Object... params) throws SQLException {
		final List<T> results = query(sql, rowMapper, params);
		if (results.isEmpty()) {
			return null;
		}
		if (results.size() > 1) {
			throw new IncorrectResultSizeException(1, results.size());
		}
		return results.get(0);
	}

	private PreparedStatementCreator preparedStatementCreator(final String sql, final Object... params) {
		return connection -> {
			final PreparedStatement statement = connection.prepareStatement(sql);
			try {
				for (int i = 0; i < params.length; i++) {
					statement.setObject(i + 1, params[i]);
				}
				return statement;
			} catch (SQLException e) {
				statement.close();
				throw e;
			}
		};
	}
}
