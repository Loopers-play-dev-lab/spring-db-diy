package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.jdbc.datasource.DataSource;

import javax.annotation.Nullable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public abstract class SelectJdbcTemplate {
    private final DataSource dataSource;

    protected SelectJdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public Member findById(String sql) throws SQLException {
        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameter(ps);

            try (ResultSet rs = ps.executeQuery()) {
                return mapRow(rs);
            }
        }
    }

    abstract void setParameter(PreparedStatement ps) throws SQLException;

    abstract Member mapRow(ResultSet rs) throws SQLException;
}
