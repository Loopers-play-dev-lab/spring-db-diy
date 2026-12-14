package com.diy.framework.jdbc.core.namedparam;

import java.util.List;
import java.util.Map;

import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import com.diy.framework.jdbc.datasource.DataSource;

public class NamedParameterJdbcTemplate {

	private final JdbcTemplate jdbcTemplate;

	public NamedParameterJdbcTemplate(final DataSource dataSource) {
		this.jdbcTemplate = new JdbcTemplate(dataSource);
	}

	public int update(final String sql, final Map<String, ?> paramMap) {
		final ParsedSql parsedSql = ParsedSql.parse(sql, paramMap);

		return jdbcTemplate.update(parsedSql.getSql(), parsedSql.getArgs());
	}

	public <T> List<T> query(final String sql, final Map<String, ?> paramMap, final RowMapper<T> rowMapper) {
		final ParsedSql parsedSql = ParsedSql.parse(sql, paramMap);

		return jdbcTemplate.query(parsedSql.getSql(), rowMapper, parsedSql.getArgs());
	}

	public <T> T queryForObject(final String sql, final Map<String, ?> paramMap, final RowMapper<T> rowMapper) {
		final ParsedSql parsedSql = ParsedSql.parse(sql, paramMap);

		return jdbcTemplate.queryForObject(parsedSql.getSql(), rowMapper, parsedSql.getArgs());
	}
}
