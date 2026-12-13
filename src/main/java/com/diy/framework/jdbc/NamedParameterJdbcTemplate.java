package com.diy.framework.jdbc;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class NamedParameterJdbcTemplate {
    private final JdbcTemplate jdbcTemplate;

    public NamedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int update(String sql, Map<String, ?> params) throws SQLException {
        ParsedSql parse = ParsedSql.parse(sql);
        return jdbcTemplate.update(parse.sql(), parse.argsFrom(params));
    }

    public <T> List<T> query(String sql, Map<String, ?> params, RowMapper<T> rowMapper) throws SQLException {
        ParsedSql parse = ParsedSql.parse(sql);
        return jdbcTemplate.query(parse.sql(), rowMapper, parse.argsFrom(params));
    }

    public <T> Optional<T> queryForObject(String sql, Map<String, ?> params, RowMapper<T> rowMapper) throws SQLException {
        ParsedSql parse = ParsedSql.parse(sql);
        return jdbcTemplate.queryForObject(parse.sql(), rowMapper, parse.argsFrom(params));
    }
}
