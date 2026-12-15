package com.diy.framework.jdbc.template;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.Function;

public interface JdbcOperator {

    void execute(PreparedStatementCreator creator) throws SQLException;

    int update(PreparedStatementCreator creator) throws SQLException;

    <T> T query(PreparedStatementCreator creator, Function<ResultSet, T> callback) throws SQLException;
}
