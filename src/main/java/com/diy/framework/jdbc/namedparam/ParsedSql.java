package com.diy.framework.jdbc.namedparam;

import java.util.List;
import java.util.regex.Pattern;

record ParsedSql(String sql, List<String> namedParameters) {
    private static final Pattern PARAM = Pattern.compile(":([a-zA-Z_]\\w*)");

    static ParsedSql parse(String sql) {
        List<String> namedParameters =
                PARAM.matcher(sql).results().map(m -> m.group(1)).toList();
        String parsedSql = PARAM.matcher(sql).replaceAll("?");
        return new ParsedSql(parsedSql, namedParameters);
    }
}
