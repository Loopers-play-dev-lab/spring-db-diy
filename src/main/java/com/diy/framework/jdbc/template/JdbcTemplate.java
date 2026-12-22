package com.diy.framework.jdbc.template;

import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcTemplate implements JdbcOperator {

    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void execute(String sql) throws SQLException {
        var connection = getConnection();

        try (var statement = connection.prepareStatement(sql)) {
            statement.execute();
        } finally {
            closeConnection(connection);
        }
    }

    @Override
    public int update(String sql, Object... args) throws SQLException {
        var connection = getConnection();

        try (var statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }
            return statement.executeUpdate();
        } finally {
            closeConnection(connection);
        }
    }

    @Override
    public <T> T queryForObject(String sql, RowMapper<T> rowMapper, Object... args) throws SQLException {
        var connection = getConnection();

        try (var statement = connection.prepareStatement(sql);
        ) {

            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }

            try (var resultSet = statement.executeQuery()) {
                if (!resultSet.next()) return null;
                return rowMapper.apply(resultSet);
            }

        } finally {
            closeConnection(connection);
        }
    }

    @Override
    public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) throws SQLException {
        var connection = getConnection();

        try (var statement = connection.prepareStatement(sql);
        ) {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }

            try (var resultSet = statement.executeQuery()) {
                var list = new ArrayList<T>();
                while (resultSet.next()) {
                    list.add(rowMapper.apply(resultSet));
                }
                return list;
            }
        } finally {
            closeConnection(connection);
        }
    }

    private Connection getConnection() throws SQLException {
        Connection connection = ConnectionHolder.getConnection();
        if (connection == null) {
            connection = dataSource.getConnection();
        }
        return connection;
    }

    private void closeConnection(Connection connection) throws SQLException {
       if (connection != ConnectionHolder.getConnection()) {
           connection.close();
       }
    }
}
