package com.diy.framework.jdbc.core;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceUtils;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JdbcTemplate {

    private final DataSource dataSource;

    public JdbcTemplate(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int update(final PreparedStatementCreator psc) {
        return execute(psc, PreparedStatement::executeUpdate);
    }

    public <T> List<T> query(final PreparedStatementCreator psc, final RowMapper<T> rowMapper) {
        return execute(psc, statement -> {
            try (final ResultSet resultSet = statement.executeQuery()) {
                final List<T> results = new ArrayList<>();
                int rowNum = 0;
                while (resultSet.next()) {
                    results.add(rowMapper.mapRow(resultSet, rowNum++));
                }
                return results;
            }
        });
    }

    public int update(final String sql, final Object... args) {
        return update(preparedStatementCreator(sql, args));
    }

    public <T> List<T> query(final String sql, final RowMapper<T> rowMapper, final Object... args) {
        return query(preparedStatementCreator(sql, args), rowMapper);
    }

    public <T> T queryForObject(final String sql, final RowMapper<T> rowMapper, final Object... args) {
        return query(sql, rowMapper, args).getFirst();
    }

    private <T> T execute(final PreparedStatementCreator psc, final PreparedStatementCallback<T> action) {
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(dataSource);
            try (final PreparedStatement statement = psc.createPreparedStatement(connection)) {
                return action.doInPreparedStatement(statement);
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally {
            release(connection);
        }
    }

    private void release(final Connection connection) {
        try {
            DataSourceUtils.releaseConnection(connection, dataSource);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

    private PreparedStatementCreator preparedStatementCreator(final String sql, final Object[] args) {
        return connection -> {
            final PreparedStatement statement = connection.prepareStatement(sql);
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }
            return statement;
        };
    }

    @FunctionalInterface
    private interface PreparedStatementCallback<T> {
        T doInPreparedStatement(PreparedStatement statement) throws SQLException;
    }
}
