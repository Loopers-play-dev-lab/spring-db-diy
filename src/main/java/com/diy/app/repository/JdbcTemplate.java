package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public abstract class JdbcTemplate {

    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member) throws SQLException {
        final String sql = createQuery();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            setParameter(member, ps);
            ps.executeUpdate();
        }
    }

    abstract String createQuery();
    abstract void setParameter(Member member, PreparedStatement ps) throws SQLException;
}
