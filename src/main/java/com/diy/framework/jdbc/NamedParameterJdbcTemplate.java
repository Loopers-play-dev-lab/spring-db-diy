package com.diy.framework.jdbc;

import com.diy.framework.context.annotation.Component;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class NamedParameterJdbcTemplate {

    private static final Pattern NAMED_PARAMETER =
            Pattern.compile(":([A-Za-z][A-Za-z0-9_]*)");

    private final JdbcTemplate jdbcTemplate;

    public NamedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public int update(String sql, Map<String, ?> paramMap) throws SQLException {
        ParsedSql parsedSql = parseSql(sql, paramMap);
        return jdbcTemplate.update(parsedSql.sql(), parsedSql.args());
    }

    public <T> List<T> query(
            String sql,
            Map<String, ?> paramMap,
            RowMapper<T> rowMapper
    ) throws SQLException {
        ParsedSql parsedSql = parseSql(sql, paramMap);
        return jdbcTemplate.query(parsedSql.sql(), rowMapper, parsedSql.args());
    }

    public <T> T queryForObject(
            String sql,
            Map<String, ?> paramMap,
            RowMapper<T> rowMapper
    ) throws SQLException {
        ParsedSql parsedSql = parseSql(sql, paramMap);
        return jdbcTemplate.queryForObject(parsedSql.sql(), rowMapper, parsedSql.args());
    }

    private ParsedSql parseSql(String sql, Map<String, ?> paramMap) {
        Matcher matcher = NAMED_PARAMETER.matcher(sql);
        StringBuffer parsedSql = new StringBuffer();
        List<Object> args = new ArrayList<>();

        while (matcher.find()) {
            String name = matcher.group(1);
            if (!paramMap.containsKey(name)) {
                throw new IllegalArgumentException("파라미터가 없습니다: " + name);
            }

            args.add(paramMap.get(name));
            matcher.appendReplacement(parsedSql, "?");
        }

        matcher.appendTail(parsedSql);
        return new ParsedSql(parsedSql.toString(), args.toArray());
    }

    private record ParsedSql(String sql, Object[] args) {
    }
}
