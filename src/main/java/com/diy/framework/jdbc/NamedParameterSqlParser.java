package com.diy.framework.jdbc;

import java.util.ArrayList;
import java.util.List;

class NamedParameterSqlParser {

    ParsedSql parse(final String sql) {
        final StringBuilder parsed = new StringBuilder();
        final List<String> parameterNames = new ArrayList<>();
        int index = 0;

        while (index < sql.length()) {
            final char current = sql.charAt(index);

            if (isQuote(current)) {
                final int end = findQuoteEnd(sql, index);
                parsed.append(sql, index, end);
                index = end;
            } else if (sql.startsWith("::", index)) {
                parsed.append("::");
                index += 2;
            } else if (isParameterStart(sql, index)) {
                final int end = findNameEnd(sql, index + 1);
                parameterNames.add(sql.substring(index + 1, end));
                parsed.append('?');
                index = end;
            } else {
                parsed.append(current);
                index++;
            }
        }

        return new ParsedSql(parsed.toString(), parameterNames);
    }

    private boolean isQuote(final char character) {
        return character == '\'' || character == '"' || character == '`';
    }

    private int findQuoteEnd(final String sql, final int start) {
        final int closing = sql.indexOf(sql.charAt(start), start + 1);

        if (closing == -1) {
            return sql.length();
        }

        return closing + 1;
    }

    private boolean isParameterStart(final String sql, final int index) {
        return sql.charAt(index) == ':'
                && index + 1 < sql.length()
                && Character.isJavaIdentifierStart(sql.charAt(index + 1));
    }

    private int findNameEnd(final String sql, final int start) {
        int end = start;

        while (end < sql.length() && Character.isJavaIdentifierPart(sql.charAt(end))) {
            end++;
        }

        return end;
    }
}
