package com.diy.framework.jdbc;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class NamedParameterJdbcTemplate {
	private final JdbcTemplate jdbcTemplate;

	public NamedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	public int update(final String sql, final Map<String, ?> params) throws SQLException {
		final ParsedSql parsed = parse(sql);
		return jdbcTemplate.update(parsed.sql(), toArguments(parsed, params));
	}

	public <T> T queryForObject(final String sql, final Map<String, ?> params, final RowMapper<T> rowMapper) throws SQLException {
		final ParsedSql parsed = parse(sql);
		return jdbcTemplate.queryForObject(parsed.sql(), rowMapper, toArguments(parsed, params));
	}

	public <T> List<T> query(final String sql, final Map<String, ?> params, final RowMapper<T> rowMapper) throws SQLException {
		final ParsedSql parsed = parse(sql);
		return jdbcTemplate.query(parsed.sql(), rowMapper, toArguments(parsed, params));
	}

	static ParsedSql parse(final String sql) {
		final StringBuilder positional = new StringBuilder(sql.length());
		final List<String> names = new ArrayList<>();
		char quote = 0;

		int i = 0;
		while (i < sql.length()) {
			final char c = sql.charAt(i);

			if (quote != 0) {
				if (c == quote) {
					quote = 0;
				}
				positional.append(c);
				i++;
				continue;
			}

			if (c == '\'' || c == '"') {
				quote = c;
				positional.append(c);
				i++;
				continue;
			}

			if (c == ':' && i + 1 < sql.length() && sql.charAt(i + 1) == ':') {
				positional.append("::");
				i += 2;
				continue;
			}

			if (c == ':' && i + 1 < sql.length() && isNameStart(sql.charAt(i + 1))) {
				int end = i + 2;
				while (end < sql.length() && isNamePart(sql.charAt(end))) {
					end++;
				}
				names.add(sql.substring(i + 1, end));
				positional.append('?');
				i = end;
				continue;
			}

			positional.append(c);
			i++;
		}
		return new ParsedSql(positional.toString(), names);
	}

	private static boolean isNameStart(final char c) {
		return Character.isLetter(c) || c == '_';
	}

	private static boolean isNamePart(final char c) {
		return Character.isLetterOrDigit(c) || c == '_';
	}

	private Object[] toArguments(final ParsedSql parsed, final Map<String, ?> params) {
		final List<Object> args = new ArrayList<>();
		for (final String paramName : parsed.names()) {
			if (!params.containsKey(paramName)) {
				throw new IllegalArgumentException("파라미터가 없습니다: " + paramName);
			}
			args.add(params.get(paramName));
		}
		return args.toArray();
	}

	record ParsedSql(String sql, List<String> names) {
	}
}
