package com.diy.framework.jdbc.template;

import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.Function;

public class JdbcTemplate implements JdbcOperator {

    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void execute(PreparedStatementCreator creator) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = creator.createPreparedStatement(connection)) {
            statement.execute();
        }
    }

    @Override
    public int update(PreparedStatementCreator creator) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = creator.createPreparedStatement(connection)) {
            return statement.executeUpdate();
        }
    }

    @Override
    public <T> T query(PreparedStatementCreator creator, Function<ResultSet, T> callback) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = creator.createPreparedStatement(connection);
             ResultSet resultSet = statement.executeQuery()
        ) {

            return callback.apply(resultSet);
        }
    }
}
