package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.RowMapper;

import java.util.List;
import java.util.Map;

public class NamedParameterJdbcTemplate {

    private final JdbcTemplate jdbcTemplate;

    public NamedParameterJdbcTemplate(final JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public NamedParameterJdbcTemplate(final DataSource dataSource) {
        this(new JdbcTemplate(dataSource));
    }

    public int update(final String sql, final Map<String, ?> paramMap) {
        final ParsedSql parsed = ParsedSql.parse(sql);
        return jdbcTemplate.update(parsed.sql(), parsed.toArgs(paramMap));
    }

    public <T> List<T> query(final String sql, final Map<String, ?> paramMap, final RowMapper<T> rowMapper) {
        final ParsedSql parsed = ParsedSql.parse(sql);
        return jdbcTemplate.query(parsed.sql(), rowMapper, parsed.toArgs(paramMap));
    }

    public <T> T queryForObject(final String sql, final Map<String, ?> paramMap, final RowMapper<T> rowMapper) {
        final ParsedSql parsed = ParsedSql.parse(sql);
        return jdbcTemplate.queryForObject(parsed.sql(), rowMapper, parsed.toArgs(paramMap));
    }
}
