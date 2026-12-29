package com.diy.framework.jdbc.template;

import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class NamedJdbcTemplate implements NamedJdbcOperator {

    private final DataSource dataSource;

    public NamedJdbcTemplate(DataSource dataSource) {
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
    public int update(String sql, Map<String, ?> paramMap) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = bindParam(connection, sql, paramMap)) {
            return statement.executeUpdate();
        }
    }

    @Override
    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = bindParam(connection, sql, paramMap);
        ) {
            try (var resultSet = statement.executeQuery()) {
                if (!resultSet.next()) return null;
                return rowMapper.apply(resultSet);
            }
        }
    }

    @Override
    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) throws SQLException {
        try (var connection = dataSource.getConnection();
             var statement = bindParam(connection, sql, paramMap);
        ) {
            try (var resultSet = statement.executeQuery()) {
                var list = new ArrayList<T>();
                while (resultSet.next()) {
                    list.add(rowMapper.apply(resultSet));
                }
                return list;
            }
        }
    }

    private PreparedStatement bindParam(Connection connection, String sql, Map<String, ?> paramMap) throws SQLException {
        var pattern = Pattern.compile(":([a-zA-Z_]\\w*)");

        ArrayList<String> params = pattern.matcher(sql)
                .results()
                .map(match -> match.group(1))
                .collect(Collectors.toCollection(ArrayList::new));

        String jdbcSql = pattern.matcher(sql).replaceAll("?");

        PreparedStatement statement = connection.prepareStatement(jdbcSql);

        for (int i = 0; i < params.size(); i++ ) {
            String key = params.get(i);
            Object value = paramMap.get(key);

            if (value == null) {
                throw new SQLException("Bind Parameter " + key + " is null");
            }

            statement.setObject(i + 1, paramMap.get(key));
        }

        return statement;
    }
}
