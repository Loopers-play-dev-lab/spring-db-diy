package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.datasource.pool.ConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JDBCContext {

    private final ConnectionPool connectionPool;

    public JDBCContext(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    public int workWithStatementStrategy(StatementStrategy stmt) throws SQLException, InterruptedException {
        Connection connection = connectionPool.getConnection();
        try (PreparedStatement ps = stmt.makePreparedStatement(connection)) {
            return ps.executeUpdate();
        } finally {
            connectionPool.release(connection);
        }
    }

    public <T> T query(
            StatementStrategy stmt,
            RowMapper<T> rowMapper
    ) throws SQLException, InterruptedException {
        Connection connection = connectionPool.getConnection();

        try (PreparedStatement statement = stmt.makePreparedStatement(connection);) {
            ResultSet resultSet = statement.executeQuery();

            if (!resultSet.next()) {
                return null;
            }

            return rowMapper.mapRow(resultSet);
        } finally {
            connectionPool.release(connection);
        }
    }
}
