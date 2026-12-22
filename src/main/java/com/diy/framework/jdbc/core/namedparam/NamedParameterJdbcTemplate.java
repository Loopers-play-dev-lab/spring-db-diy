package com.diy.framework.jdbc.core.namedparam;

import com.diy.framework.dao.DataAccessException;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import java.util.List;
import java.util.Map;

public class NamedParameterJdbcTemplate {
    private final JdbcTemplate jdbcTemplate;

    public NamedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int update(String sql, Map<String, ?> paramMap) {
        ParsedSql parsedSql = ParsedSql.parse(sql);
        return jdbcTemplate.update(parsedSql.sql(), buildValueArray(parsedSql, paramMap));
    }

    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        ParsedSql parsedSql = ParsedSql.parse(sql);
        return jdbcTemplate.query(parsedSql.sql(), rowMapper, buildValueArray(parsedSql, paramMap));
    }

    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        ParsedSql parsedSql = ParsedSql.parse(sql);
        return jdbcTemplate.queryForObject(parsedSql.sql(), rowMapper, buildValueArray(parsedSql, paramMap));
    }

    private Object[] buildValueArray(ParsedSql parsedSql, Map<String, ?> paramMap) {
        return parsedSql.parameterNames().stream()
                .map(paramName -> {
                    if (!paramMap.containsKey(paramName)) {
                        throw new DataAccessException("No value provided for the parameter: " + paramName);
                    }
                    return paramMap.get(paramName);
                })
                .toArray();
    }
}
