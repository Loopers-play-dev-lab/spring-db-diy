package com.diy.framework.jdbc;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public record ParsedSql(String sql, List<String> paramNames) {

    public static ParsedSql parse(String sql) {
        StringBuilder sb = new StringBuilder();
        List<String> names = new ArrayList<>();
        boolean inQuotes = false;

        int i = 0;
        int len = sql.length();
        while (i < len) {
            char c = sql.charAt(i);

            if (c == '\'') {
                inQuotes = !inQuotes;
                sb.append(c);
                i++;
                continue;
            }

            if (inQuotes) {
                sb.append(c);
                i++;
                continue;
            }

            // 줄 주석: 줄 끝(개행 직전) 또는 문자열 끝까지 그대로 복사
            if (startsWith(sql, i, "--")) {
                int end = sql.indexOf('\n', i);
                end = (end == -1) ? len : end;
                sb.append(sql, i, end);
                i = end;
                continue;
            }

            if (startsWith(sql, i, "/*")) {
                int close = sql.indexOf("*/", i + 2);
                int end = (close == -1) ? len : close + 2;
                sb.append(sql, i, end);
                i = end;
                continue;
            }

            if (startsWith(sql, i, "::")) {
                sb.append("::");
                i += 2;
                continue;
            }

            if (c == ':' && i + 1 < len && isNameChar(sql.charAt(i + 1))) {
                int start = i + 1;
                int end = start;
                while (end < len && isNameChar(sql.charAt(end))) {
                    end++;
                }

                names.add(sql.substring(start, end));
                sb.append("?");
                i = end;
                continue;
            }

            sb.append(c);
            i++;
        }

        return new ParsedSql(sb.toString(), List.copyOf(names));
    }

    private static boolean startsWith(String sql, int index, String token) {
        return sql.startsWith(token, index);
    }

    private static boolean isNameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_';
    }

    public Object[] argsFrom(Map<String, ?> params) {
        Objects.requireNonNull(params, "params는 null일 수 없습니다. 파라미터가 없으면 빈 Map을 전달하세요.");

        Object[] args = new Object[paramNames.size()];
        for (int i = 0; i < paramNames.size(); i++) {
            String name = paramNames.get(i);
            if (!params.containsKey(name)) {
                throw new IllegalArgumentException("파라미터 값이 없습니다 : " + name);
            }
            args[i] = params.get(name);
        }

        return args;
    }
}
