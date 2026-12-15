package com.diy.framework.jdbc;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NamedParameterJdbcTemplate {
	private static final Pattern PARAMETER = Pattern.compile(":(\\w+)");
	private JdbcTemplate jdbcTemplate;

	public NamedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public int update(final String sql, final Map<String, ?> params) throws SQLException {
		return jdbcTemplate.update(toPositionalSQL(sql), toArguments(sql,params));
	}

	public <T> T queryForObject(final String sql, final Map<String, ?> params, final RowMapper<T> rowMapper) throws SQLException {
		return jdbcTemplate.queryForObject(toPositionalSQL(sql), rowMapper, toArguments(sql,params));
	}

	public <T> List<T> query(final String sql, final Map<String, ?> params, final RowMapper<T> rowMapper) throws SQLException {
		return jdbcTemplate.query(toPositionalSQL(sql), rowMapper, toArguments(sql,params));
	}

	private String toPositionalSQL(final String sql){
		return	PARAMETER.matcher(sql).replaceAll("?");
	}

	private Object[] toArguments(final String sql, final Map<String, ?> params) throws SQLException {
		final List<Object> args = new ArrayList<>();
		final Matcher matcher = PARAMETER.matcher(sql);
		while(matcher.find()){
			final String paramName = matcher.group(1);
			if(!params.containsKey(paramName)){
				throw new IllegalArgumentException("파라미터가 없습니다: "+paramName);
			}
			args.add(params.get(paramName));
		}
		return args.toArray();
	}
}
