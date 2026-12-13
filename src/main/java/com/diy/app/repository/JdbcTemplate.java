package com.diy.app.repository;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.PrepareStatementSetter;
import com.diy.framework.jdbc.datasource.RowMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class JdbcTemplate {

    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void executeUpdate(String sql, PrepareStatementSetter pss) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            pss.setParameter(ps);
            ps.executeUpdate();
        }
    }

    public void executeUpdate(String sql, Object... parameters) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int parameterIndex = 1;
            for(Object param : parameters) {
                ps.setObject(parameterIndex, param);
                parameterIndex++;
            }

            ps.executeUpdate();
        }
    }

    public <T> T executeQuery(String sql, PrepareStatementSetter pss, RowMapper<T> rm) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            pss.setParameter(ps);

            try (ResultSet rs = ps.executeQuery()) {
                if(!rs.next()) {
                    return null;
                }
                return rm.mapRow(rs);
            }
        }
    }

    public <T> T executeQuery(String sql, RowMapper<T> rm, Object... parameters) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int parameterIndex = 1;
            for(Object param : parameters) {
                ps.setObject(parameterIndex, param);
                parameterIndex++;
            }

            try (ResultSet rs = ps.executeQuery()) {
                if(!rs.next()) {
                    return null;
                }
                return rm.mapRow(rs);
            }
        }
    }
}
