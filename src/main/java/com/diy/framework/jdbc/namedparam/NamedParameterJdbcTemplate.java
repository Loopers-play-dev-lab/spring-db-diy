package com.diy.framework.jdbc.namedparam;

import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.RowMapper;
import java.util.ArrayList;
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
        List<String> parameterNames = new ArrayList<>();
        String parsedSql = PARAM.matcher(sql).replaceAll(match -> {
            parameterNames.add(match.group(1));
            return "?";
        });
        Object[] parameters = parameterNames.stream().map(paramMap::get).toArray();
        return jdbcTemplate.update(parsedSql, parameters);
    }

    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        List<String> parameterNames = new ArrayList<>();
        String parsedSql = PARAM.matcher(sql).replaceAll(match -> {
            parameterNames.add(match.group(1));
            return "?";
        });
        Object[] parameters = parameterNames.stream().map(paramMap::get).toArray();
        return jdbcTemplate.query(parsedSql, rowMapper, parameters);
    }

    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        List<String> parameterNames = new ArrayList<>();
        String parsedSql = PARAM.matcher(sql).replaceAll(match -> {
            parameterNames.add(match.group(1));
            return "?";
        });
        Object[] parameters = parameterNames.stream().map(paramMap::get).toArray();
        return jdbcTemplate.queryForObject(parsedSql, rowMapper, parameters);
    }
}
