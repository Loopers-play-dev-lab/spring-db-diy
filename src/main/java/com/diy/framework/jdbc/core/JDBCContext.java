package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.datasource.pool.ConnectionPool;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class JDBCContext {

    private final ConnectionPool connectionPool;

    public JDBCContext(ConnectionPool connectionPool) {
        this.connectionPool = connectionPool;
    }

    /**
     * SQL에 포함된 named parameter를 '?'로 치환
     */
    private String parseSql(String sql) {
        Pattern pattern = Pattern.compile(":([a-zA-Z_][a-zA-Z0-9_]*)");
        Matcher matcher = pattern.matcher(sql);

        return matcher.replaceAll("?");
    }

    /**
     * named parameter를 PreparedStatement에 바인딩
     * SQL에 포함된 named parameter를 '?'로 치환한 후, PreparedStatement에 바인딩
     */
    private void bindParameters(
            PreparedStatement statement,
            String sql,
            Map<String, ?> paramMap
    ) throws SQLException {
        Pattern pattern = Pattern.compile(":([a-zA-Z_][a-zA-Z0-9_]*)");
        Matcher matcher = pattern.matcher(sql);

        int index = 1;

        while (matcher.find()) {
            String paramName = matcher.group(1);

            if (!paramMap.containsKey(paramName)) {
                throw new IllegalArgumentException("파라미터가 없습니다: " + paramName);
            }

            statement.setObject(index++, paramMap.get(paramName));
        }
    }

    public int update(String sql, Map<String, ?> paramMap) throws SQLException, InterruptedException {
        Connection connection = connectionPool.getConnection();
        try {
            String parsedSql = parseSql(sql);

            try (PreparedStatement statement = connection.prepareStatement(parsedSql)) {
                bindParameters(statement, sql, paramMap);
                return statement.executeUpdate();
            }
        } finally {
            connectionPool.release(connection);
        }
    }

    public <T> List<T> query(
            String sql,
            Map<String, ?> paramMap,
            RowMapper<T> rowMapper
    ) throws SQLException, InterruptedException {
        Connection connection = connectionPool.getConnection();
        try {
            String parsedSql = parseSql(sql);

            try (PreparedStatement statement = connection.prepareStatement(parsedSql)) {
                bindParameters(statement, sql, paramMap);
                ResultSet resultSet = statement.executeQuery();

                List<T> results = new ArrayList<>();
                while (resultSet.next()) {
                    results.add(rowMapper.mapRow(resultSet));
                }

                return results;
            }
        } finally {
            connectionPool.release(connection);
        }
    }

    public <T> T queryForObject(
            String sql,
            Map<String, ?> paramMap,
            RowMapper<T> rowMapper
    ) throws SQLException, InterruptedException {
        Connection connection = connectionPool.getConnection();

        try {
            String parsedSql = parseSql(sql);
            try (PreparedStatement statement = connection.prepareStatement(parsedSql)) {
                bindParameters(statement, sql, paramMap);
                ResultSet resultSet = statement.executeQuery();

                if (!resultSet.next()) {
                    return null;
                }

                return rowMapper.mapRow(resultSet);
            }
        } finally {
            connectionPool.release(connection);
        }
    }
}
