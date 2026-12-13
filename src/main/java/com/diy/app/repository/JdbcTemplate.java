package com.diy.app.repository;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.PrepareStatementSetter;
import com.diy.framework.jdbc.datasource.RowMapper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class JdbcTemplate {

    private final DataSource dataSource;

    protected JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void executeUpdate(String sql, PrepareStatementSetter pss) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            pss.setParameter(ps);
            ps.executeUpdate();
        }
    }

    public Object findById(String sql) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameter(ps);

            try (ResultSet rs = ps.executeQuery()) {
                return mapRow(rs);
            }
        }
    }


    public Object findById(String sql, PrepareStatementSetter pss, RowMapper rm) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            pss.setParameter(ps);

            try (ResultSet rs = ps.executeQuery()) {
                return rm.mapRow(rs);
            }
        }
    }

    abstract void setParameter(PreparedStatement ps) throws SQLException;

    abstract Object mapRow(ResultSet rs) throws SQLException;
}
