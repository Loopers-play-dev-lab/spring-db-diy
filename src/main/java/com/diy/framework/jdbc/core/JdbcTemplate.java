package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.PrepareStatementSetter;
import com.diy.framework.jdbc.datasource.RowMapper;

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

    private void executeUpdate(String sql, PrepareStatementSetter pss) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            pss.setParameter(ps);
            ps.executeUpdate();
        }
    }

    public void executeUpdate(String sql, Object... parameters) throws SQLException {
        executeUpdate(sql, createPrepareStatementSetter(parameters));
    }

    public <T> T executeQuery(String sql, RowMapper<T> rm, PrepareStatementSetter pss) throws SQLException {
        List<T> list = list(sql, rm, pss);
        if (list.isEmpty()) {
            return null;
        }

        return list.getFirst();
    }

    public <T> List<T> list(String sql, RowMapper<T> rm) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(rm.mapRow(rs));
                }

                return result;
            }
        }
    }

    private <T> List<T> list(String sql, RowMapper<T> rm, PrepareStatementSetter pss) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            pss.setParameter(ps);

            try (ResultSet rs = ps.executeQuery()) {
                List<T> result = new ArrayList<>();
                while (rs.next()) {
                    result.add(rm.mapRow(rs));
                }

                return result;
            }
        }
    }

    public <T> List<T> list(String sql, RowMapper<T> rm, Object... parameters) throws SQLException {
        return list(sql, rm, createPrepareStatementSetter(parameters));
    }

    public <T> T executeQuery(String sql, RowMapper<T> rm, Object... parameters) throws SQLException {
        return executeQuery(sql, rm, createPrepareStatementSetter(parameters));
    }

    @Nonnull
    private static PrepareStatementSetter createPrepareStatementSetter(Object[] parameters) {
        return ps -> {
            int parameterIndex = 1;
            for(Object param : parameters) {
                ps.setObject(parameterIndex, param);
                parameterIndex++;
            }
        };
    }
}
