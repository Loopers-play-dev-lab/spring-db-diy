package com.diy.app;

import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.jdbc.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public abstract class JdbcTemplate {
    private final DataSource dataSource;

    protected JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int update(Member member) {
        String sql = createQuery();
        try (Connection conn = dataSource.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            setValues(member, ps);

            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    protected abstract String createQuery();

    protected abstract void setValues(Member member, PreparedStatement ps) throws SQLException;
}
