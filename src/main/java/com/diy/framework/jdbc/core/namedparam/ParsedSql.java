package com.diy.framework.jdbc.core.namedparam;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class ParsedSql {

	private static final char PARAMETER_PREFIX = ':';
	private static final String PLACEHOLDER = "?";

	private final String sql;
	private final Object[] args;

	private ParsedSql(final String sql, final Object[] args) {
		this.sql = sql;
		this.args = args;
	}

	static ParsedSql parse(final String namedSql, final Map<String, ?> paramMap) {
		final StringBuilder sql = new StringBuilder(namedSql.length());
		final List<Object> args = new ArrayList<>();

		int i = 0;
		while (i < namedSql.length()) {
			final char c = namedSql.charAt(i);
			if (c != PARAMETER_PREFIX) {
				sql.append(c);
				i++;
				continue;
			}

			int nameEnd = i + 1;
			while (nameEnd < namedSql.length()) {
				final char nameChar = namedSql.charAt(nameEnd);
				final boolean isNameChar = (nameChar >= 'a' && nameChar <= 'z')
					|| (nameChar >= 'A' && nameChar <= 'Z')
					|| (nameChar >= '0' && nameChar <= '9')
					|| nameChar == '_';
				if (!isNameChar) {
					break;
				}
				nameEnd++;
			}
			if (nameEnd == i + 1) {
				sql.append(c);
				i++;
				continue;
			}

			final String parameterName = namedSql.substring(i + 1, nameEnd);
			if (!paramMap.containsKey(parameterName)) {
				throw new IllegalArgumentException("SQL 파라미터의 값이 없습니다. name=" + parameterName);
			}
			sql.append(PLACEHOLDER);
			args.add(paramMap.get(parameterName));
			i = nameEnd;
		}

		return new ParsedSql(sql.toString(), args.toArray());
	}

	String getSql() {
		return sql;
	}

	Object[] getArgs() {
		return args;
	}
}
