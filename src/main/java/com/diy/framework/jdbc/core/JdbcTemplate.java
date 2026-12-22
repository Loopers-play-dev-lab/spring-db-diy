package com.diy.framework.jdbc.core;

import com.diy.framework.dao.DataAccessException;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceUtils;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcTemplate {
    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int update(String sql, PreparedStatementSetter pss) {
        return execute(sql, ps -> {
            pss.setValues(ps);
            return ps.executeUpdate();
        });
    }

    public int update(String sql, Object... parameters) {
        return update(sql, createPreparedStatementSetter(parameters));
    }

    public <T> List<T> query(String sql, PreparedStatementSetter pss, RowMapper<T> rowMapper) {
        return execute(sql, ps -> {
            pss.setValues(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(rowMapper.mapRow(rs));
                }
                return result;
            }
        });
    }

    public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... parameters) {
        return query(sql, createPreparedStatementSetter(parameters), rowMapper);
    }

    public <T> T queryForObject(String sql, RowMapper<T> rowMapper, Object... parameters) {
        List<T> result = query(sql, rowMapper, parameters);
        if (result.isEmpty()) {
            return null;
        }
        if (result.size() > 1) {
            throw new DataAccessException("Incorrect result size: expected 1, actual " + result.size());
        }
        return result.getFirst();
    }

    public <T> T execute(PreparedStatementCreator psc, PreparedStatementCallback<T> action) {
        Connection con = DataSourceUtils.getConnection(dataSource);
        try (PreparedStatement ps = psc.createPreparedStatement(con)) {
            return action.doInPreparedStatement(ps);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        } finally {
            DataSourceUtils.releaseConnection(con, dataSource);
        }
    }

    public <T> T execute(String sql, PreparedStatementCallback<T> action) {
        return execute(con -> con.prepareStatement(sql), action);
    }

    private PreparedStatementSetter createPreparedStatementSetter(Object... parameters) {
        return ps -> {
            for (int i = 0; i < parameters.length; i++) {
                ps.setObject(i + 1, parameters[i]);
            }
        };
    }
}
