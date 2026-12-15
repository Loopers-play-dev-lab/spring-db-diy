package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class NamedParameterJdbcTemplate {
    private final DataSource dataSource;

    public NamedParameterJdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }



    public int update(String sql, Map<String, ?> paramMap) throws SQLException {
        Connection con = null;
        PreparedStatement statement = null;

        int rstCount = 0;

        try {
            con = dataSource.getConnection();
            PreparedStatementCreator creator = createStatementCreator(sql, paramMap);
            statement = creator.createPreparedStatement(con);
            rstCount = statement.executeUpdate();
        } finally {
            closeResources(null, statement, con);
        }

        return rstCount;
    }
    public <T> List<T> query(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) throws SQLException {
        Connection con = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        List<T> results = new ArrayList<>();
        try {
            con = dataSource.getConnection();
            PreparedStatementCreator creator = createStatementCreator(sql, paramMap);
            statement = creator.createPreparedStatement(con);
            resultSet = statement.executeQuery();
            while (resultSet.next()) {
                results.add(rowMapper.mapRow(resultSet));
            }
        } finally {
            closeResources(resultSet, statement, con);
        }

        return results;
    }
    public <T> T queryForObject(String sql, Map<String, ?> paramMap, RowMapper<T> rowMapper) throws SQLException {
        Connection con = null;
        PreparedStatement statement = null;
        ResultSet resultSet = null;
        T result = null;
        try {
            con = dataSource.getConnection();
            PreparedStatementCreator creator = createStatementCreator(sql, paramMap);
            statement = creator.createPreparedStatement(con);
            resultSet = statement.executeQuery();
            if(resultSet.next()) {
                result = rowMapper.mapRow(resultSet);

                if (resultSet.next()) {
                    throw new SQLException("단건 조회 결과가 2행 이상입니다.");
                }
            }
        } finally {
            closeResources(resultSet, statement, con);
        }

        return result;
    }


    private PreparedStatementCreator createStatementCreator(String sql, Map<String, ?> paramMap) {
        return con -> {
            Pattern pattern = Pattern.compile(":([a-zA-Z_][a-zA-Z0-9_]*)");
            Matcher matcher = pattern.matcher(sql);
            String parsedSql = matcher.replaceAll("?");

            PreparedStatement statement = con.prepareStatement(parsedSql);

            matcher.reset();

            try {
                int i = 1;
                while (matcher.find()) {
                    String name = matcher.group(1);
                    if (!paramMap.containsKey(name)) {
                        throw new SQLException("파라미터가 없습니다: " + name);
                    }

                    Object value = paramMap.get(name);
                    statement.setObject(i, value);
                    i++;
                }
                return statement;
            } catch (SQLException e) {
                try {
                    statement.close();
                } catch (SQLException closeException) {
                    e.addSuppressed(closeException);
                }
                throw e;
            }
        };
    }

    private void closeResources(final ResultSet resultSet, final PreparedStatement statement, final Connection connection) {
        if(resultSet != null) {
            try {
                resultSet.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if(statement != null) {
            try {
                statement.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        if(connection != null) {
            try {
                connection.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

}
