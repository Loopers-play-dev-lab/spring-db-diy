package com.diy.framework.jdbc;

import java.util.List;
import java.util.Map;

public class NamedParameterJdbcTemplate {

    private final JdbcTemplate jdbcTemplate;
    private final NamedParameterSqlParser parser = new NamedParameterSqlParser();

    public NamedParameterJdbcTemplate(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int update(final String sql, final Map<String, ?> paramMap) {
        final ParsedSql parsedSql = parser.parse(sql);
        final Object[] args = toArguments(parsedSql, paramMap);

        return jdbcTemplate.update(parsedSql.sql(), args);
    }

    public <T> List<T> query(final String sql, final Map<String, ?> paramMap, final RowMapper<T> rowMapper) {
        final ParsedSql parsedSql = parser.parse(sql);
        final Object[] args = toArguments(parsedSql, paramMap);

        return jdbcTemplate.query(parsedSql.sql(), rowMapper, args);
    }

    public <T> T queryForObject(final String sql, final Map<String, ?> paramMap, final RowMapper<T> rowMapper) {
        final ParsedSql parsedSql = parser.parse(sql);
        final Object[] args = toArguments(parsedSql, paramMap);

        return jdbcTemplate.queryForObject(parsedSql.sql(), rowMapper, args);
    }

    private Object[] toArguments(final ParsedSql parsedSql, final Map<String, ?> paramMap) {
        final List<String> parameterNames = parsedSql.parameterNames();
        final Object[] args = new Object[parameterNames.size()];

        for (int i = 0; i < args.length; i++) {
            final String name = parameterNames.get(i);

            if (!paramMap.containsKey(name)) {
                throw new IllegalArgumentException("missing parameter => " + name);
            }

            args[i] = paramMap.get(name);
        }

        return args;
    }
}
