package com.diy.framework.jdbc.core;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

record ParsedSql(String sql, List<String> paramNames) {

    // (?<!:) : id::text 같은 캐스팅의 두 번째 콜론은 파라미터가 아니다.
    private static final Pattern PARAMETER_REGEX = Pattern.compile("(?<!:):([A-Za-z_][A-Za-z0-9_]*)");

    static ParsedSql parse(final String sql) {
        final List<String> names = new ArrayList<>();
        final Matcher matcher = PARAMETER_REGEX.matcher(sql);
        final StringBuilder converted = new StringBuilder();

        while (matcher.find()) {
            names.add(matcher.group(1));
            matcher.appendReplacement(converted, "?");
        }
        matcher.appendTail(converted);

        return new ParsedSql(converted.toString(), List.copyOf(names));
    }

    Object[] toArgs(final Map<String, ?> params) {
        final Object[] args = new Object[paramNames.size()];
        for (int i = 0; i < args.length; i++) {
            final String name = paramNames.get(i);
            if (!params.containsKey(name)) {
                throw new IllegalArgumentException("parameter not found: " + name);
            }
            args[i] = params.get(name);
        }
        return args;
    }
}
