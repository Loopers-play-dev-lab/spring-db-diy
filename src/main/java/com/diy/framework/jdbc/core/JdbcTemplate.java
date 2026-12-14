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

    private int update(String sql, PrepareStatementSetter pss) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            pss.setParameter(ps);
            return ps.executeUpdate();
        }
    }

    public int update(String sql, Object... args) throws SQLException {
        return update(sql, createPrepareStatementSetter(args));
    }

    public <T> T queryForObject(String sql, RowMapper<T> rm, PrepareStatementSetter pss) throws SQLException {
        List<T> list = query(sql, rm, pss);
        if (list.isEmpty()) {
            return null;
        }

        return list.getFirst();
    }

    public <T> List<T> query(String sql, RowMapper<T> rm) throws SQLException {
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

    private <T> List<T> query(String sql, RowMapper<T> rm, PrepareStatementSetter pss) throws SQLException {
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

    public <T> List<T> query(String sql, RowMapper<T> rm, Object... args) throws SQLException {
        return query(sql, rm, createPrepareStatementSetter(args));
    }

    public <T> T queryForObject(String sql, RowMapper<T> rm, Object... args) throws SQLException {
        return queryForObject(sql, rm, createPrepareStatementSetter(args));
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
