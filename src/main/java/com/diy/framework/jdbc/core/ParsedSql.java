package com.diy.framework.jdbc.core;

import java.util.List;

public record ParsedSql(String sql, List<String> paramNames) {
}
