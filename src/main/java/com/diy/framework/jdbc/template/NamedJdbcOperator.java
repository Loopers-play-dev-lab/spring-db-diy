package com.diy.framework.jdbc.template;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public interface NamedJdbcOperator {
    void execute(String sql) throws SQLException;

    int update(String sql, Map<String, ?> paramMap) throws SQLException;

    <T> List<T> query(String sql, Map<String, ?> paramMap , RowMapper<T> rowMapper) throws SQLException;

    <T> T queryForObject(String sql, Map<String, ?> paramMap ,RowMapper<T> rowMapper) throws SQLException;
}
