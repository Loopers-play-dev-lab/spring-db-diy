package com.diy.framework.jdbc.template;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class NamedJdbcTemplate implements NamedJdbcOperator {

    private final JdbcTemplate jdbcTemplate;
    private final Pattern pattern = Pattern.compile(":([a-zA-Z_]\\w*)");

    public NamedJdbcTemplate(JdbcTemplate JdbcTemplate) {
        this.jdbcTemplate = JdbcTemplate;
    }

    @Override
    public void execute(String sql) throws SQLException {
        jdbcTemplate.execute(sql);
    }

    @Override
    public int update(String sql, Map<String, ?> paramMap) throws SQLException {
        return jdbcTemplate.update(bindSql(sql), bindObject(sql, paramMap));
    }

    @Override
    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) throws SQLException {
        return jdbcTemplate.queryForObject(bindSql(sql), rowMapper, bindObject(sql, paramMap));
    }

    @Override
    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) throws SQLException {
        return jdbcTemplate.query(bindSql(sql), rowMapper, bindObject(sql, paramMap));
    }

    private String bindSql(String sql) {
        return pattern.matcher(sql).replaceAll("?");
    }

    private Object[] bindObject(String sql, Map<String, ?> paramMap) throws SQLException {
        ArrayList<String> params = pattern.matcher(sql)
                .results()
                .map(match -> match.group(1))
                .collect(Collectors.toCollection(ArrayList::new));

        Object[] values = new Object[params.size()];

        for (int i = 0; i < params.size(); i++) {
            String key = params.get(i);
            Object value = paramMap.get(key);

            if (value == null) {
                throw new SQLException("Bind Parameter " + key + " is null");
            }

            values[i] = value;
        }

        return values;
    }
}
