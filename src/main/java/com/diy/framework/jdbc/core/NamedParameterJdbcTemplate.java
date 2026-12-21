package com.diy.framework.jdbc.core;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@RequiredArgsConstructor
public class NamedParameterJdbcTemplate {

    private final JdbcTemplate jdbcTemplate;
    private static final Pattern NAME_PATTERN = Pattern.compile(":([a-zA-Z_][a-zA-Z0-9_]*)");

    // 저장, 수정, 삭제
    public int update(String sql, Map<String, ?> paramMap) {
        ParsedSql parsed = parse(sql);
        return jdbcTemplate.update(parsed.sql(), toArgs(parsed.paramNames(), paramMap));
    }

    public int update(Connection con, String sql, Map<String, ?> paramMap) {
        ParsedSql parsed = parse(sql);
        return jdbcTemplate.update(con, parsed.sql(), toArgs(parsed.paramNames(), paramMap));
    }

    // 다건 조회
    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        ParsedSql parsed = parse(sql);
        return jdbcTemplate.query(parsed.sql(), rowMapper, toArgs(parsed.paramNames(), paramMap));
    }

    public <T> List<T> query(Connection con, String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        ParsedSql parsed = parse(sql);
        return jdbcTemplate.query(con, parsed.sql(), rowMapper, toArgs(parsed.paramNames(), paramMap));
    }

    // 단건 조회
    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        ParsedSql parsed = parse(sql);
        return jdbcTemplate.queryForObject(parsed.sql(), rowMapper, toArgs(parsed.paramNames(), paramMap));
    }

    public <T> T queryForObject(Connection con, String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) {
        ParsedSql parsed = parse(sql);
        return jdbcTemplate.queryForObject(con, parsed.sql(), rowMapper, toArgs(parsed.paramNames(), paramMap));
    }

    /**
     * sql 파싱
     * :이름 을 찾아서 ? 로 변경하고, 이름은 나온 순서대로 모음
     */
    private ParsedSql parse(String sql) {
        Matcher matcher = NAME_PATTERN.matcher(sql);
        List<String> paramNames = new ArrayList<>();
        StringBuilder converted = new StringBuilder();

        while (matcher.find()) {
            paramNames.add(matcher.group(1)); // matcher.group(1): ex) ":money" 에서 ":"을 뺀 "money"
            matcher.appendReplacement(converted, "?"); // 찾은 부분을 ? 로 교체
        }
        matcher.appendTail(converted); // 마지막 매칭 뒤 남은 sql 붙이기

        return new ParsedSql(converted.toString(), paramNames);
    }

    /**
     * Map -> args 배열
     */
    private Object[] toArgs(List<String> paramNames, Map<String, ?> paramMap) {
        Object[] args = new Object[paramNames.size()];

        for (int i = 0; i < paramNames.size(); i++) {
            String name = paramNames.get(i);
            if (!paramMap.containsKey(name)) {
                throw new IllegalArgumentException("파라미터 값이 없습니다.");
            }
            args[i] = paramMap.get(name);
        }
        return args;
    }

}
