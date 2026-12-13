package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public abstract class JdbcTemplate {

    private final DataSource dataSource;

    protected JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(String sql) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameter(ps);
            ps.executeUpdate();
        }
    }

    abstract void setParameter(PreparedStatement ps) throws SQLException;
}
