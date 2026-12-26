package com.diy.framework.jdbc.core;

import com.diy.framework.datasource.DataSourceUtils;
import com.diy.framework.jdbc.datasource.DataSource;

import javax.annotation.Nonnull;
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

    private int update(String sql, PreparedStatementSetter pss) {
        Connection connection = null;
        try {
            connection = DataSourceUtils.getConnection(dataSource);
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                pss.setParameter(ps);
                return ps.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException(e);
        } finally{
            try {
                DataSourceUtils.releaseConnection(connection, dataSource);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public int update(String sql, Object... args) {
        return update(sql, createPreparedStatementSetter(args));
    }

    public <T> T queryForObject(String sql, RowMapper<T> rm, PreparedStatementSetter pss) {
        List<T> list = query(sql, rm, pss);
        if (list.isEmpty()) {
            return null;
        }
        
        if (list.size() > 1) {
            throw new IncorrectResultSizeDataAccessException(1, list.size());
        }

        return list.getFirst();
    }

    public <T> List<T> query(String sql, RowMapper<T> rm) {
        return query(sql, rm, ps -> {});
    }

    private <T> List<T> query(String sql, RowMapper<T> rm, PreparedStatementSetter pss) {
        Connection connection = null;
        try {
          connection = DataSourceUtils.getConnection(dataSource);

          try (
              PreparedStatement ps = connection.prepareStatement(sql)) {
            pss.setParameter(ps);

            try (ResultSet rs = ps.executeQuery()) {
              List<T> result = new ArrayList<>();
              while (rs.next()) {
                result.add(rm.mapRow(rs));
              }

              return result;
            }
          }

        } catch (SQLException e) {
            throw new DataAccessException(e);
        } finally {
            try {
                DataSourceUtils.releaseConnection(connection, dataSource);
            } catch (SQLException e) {
                throw new RuntimeException(e);
            }
        }
    }

    public <T> List<T> query(String sql, RowMapper<T> rm, Object... args) {
        return query(sql, rm, createPreparedStatementSetter(args));
    }

    public <T> T queryForObject(String sql, RowMapper<T> rm, Object... args) {
        return queryForObject(sql, rm, createPreparedStatementSetter(args));
    }

    @Nonnull
    private static PreparedStatementSetter createPreparedStatementSetter(Object[] parameters) {
        return ps -> {
            int parameterIndex = 1;
            for(Object param : parameters) {
                ps.setObject(parameterIndex, param);
                parameterIndex++;
            }
        };
    }
}
