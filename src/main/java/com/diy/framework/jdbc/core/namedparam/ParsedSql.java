package com.diy.framework.jdbc.core.namedparam;

import java.util.List;
import java.util.regex.Pattern;

record ParsedSql(String sql, List<String> parameterNames) {
    private static final Pattern PARAM = Pattern.compile(":([a-zA-Z_]\\w*)");

    static ParsedSql parse(String sql) {
        List<String> parameterNames =
                PARAM.matcher(sql).results().map(m -> m.group(1)).toList();
        String parsedSql = PARAM.matcher(sql).replaceAll("?");
        return new ParsedSql(parsedSql, parameterNames);
    }
}
