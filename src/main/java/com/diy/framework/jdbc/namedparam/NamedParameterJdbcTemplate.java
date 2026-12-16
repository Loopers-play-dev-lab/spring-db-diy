package com.diy.framework.jdbc.namedparam;

import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.RowMapper;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class NamedParameterJdbcTemplate {
    private final JdbcTemplate jdbcTemplate;

    private static final Pattern PARAM = Pattern.compile(":(\\w+)");

    public NamedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int update(String sql, Map<String, ?> paramMap) {
        ParsedSql parsedSql = ParsedSql.parse(sql);
        return jdbcTemplate.update(parsedSql.sql(), buildValueArray(parsedSql, paramMap));
    }

    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        ParsedSql parsedSql = ParsedSql.parse(sql);
        Object[] parameters = buildValueArray(parsedSql, paramMap);
        return jdbcTemplate.query(parsedSql.sql(), rowMapper, parameters);
    }

    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        ParsedSql parsedSql = ParsedSql.parse(sql);
        Object[] parameters = buildValueArray(parsedSql, paramMap);
        return jdbcTemplate.queryForObject(parsedSql.sql(), rowMapper, parameters);
    }

    private Object[] buildValueArray(ParsedSql parsedSql, Map<String, ?> paramMap) {
        return parsedSql
            .namedParameters()
            .stream()
                .map(param -> {
                    if (!paramMap.containsKey(param)) {
                        throw new IllegalArgumentException();
                    }
                    return paramMap.get(param);
                })
                .toArray();
    }
}
