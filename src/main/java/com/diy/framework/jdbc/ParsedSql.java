package com.diy.framework.jdbc;

import java.util.List;

record ParsedSql(String sql, List<String> parameterNames) {
}
