package com.diy.framework.jdbc.template;

import com.diy.framework.jdbc.datasource.DataSource;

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
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            statement.execute();
        }
    }

    @Override
    public int update(String sql, Object... args) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }
            return statement.executeUpdate();
        }
    }

    @Override
    public <T> T queryForObject(String sql, RowMapper<T> rowMapper, Object... args) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql);
        ) {

            for (int i = 0; i < args.length; i++) {
                statement.setObject(i + 1, args[i]);
            }

            try (var resultSet = statement.executeQuery()) {
                if (!resultSet.next()) return null;
                return rowMapper.apply(resultSet);
            }

        }
    }

    @Override
    public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = connection.prepareStatement(sql);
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
        }
    }
}
