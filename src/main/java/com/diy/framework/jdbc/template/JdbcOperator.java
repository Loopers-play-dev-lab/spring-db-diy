package com.diy.framework.jdbc.template;

import java.sql.SQLException;
import java.util.List;

public interface JdbcOperator {

    void execute(String sql) throws SQLException;

    int update(String sql, Object... args) throws SQLException;

    <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) throws SQLException;

    <T> T queryForObject(String sql, RowMapper<T> rowMapper, Object... args) throws SQLException;
}
