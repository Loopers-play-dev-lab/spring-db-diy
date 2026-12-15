package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class JdbcTemplate {

    private final DataSource dataSource;

    public JdbcTemplate(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int update(final String sql, final Object... args) {
        final PreparedStatementCreator creator = new SimplePreparedStatementCreator(sql);

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = creator.createPreparedStatement(con)) {

            bind(ps, args);

            return ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("update failed => " + sql, e);
        }
    }

    public <T> List<T> query(final String sql, final RowMapper<T> rowMapper, final Object... args) {
        final PreparedStatementCreator creator = new SimplePreparedStatementCreator(sql);

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = creator.createPreparedStatement(con)) {

            bind(ps, args);

            try (ResultSet rs = ps.executeQuery()) {
                final List<T> results = new ArrayList<>();

                while (rs.next()) {
                    results.add(rowMapper.mapRow(rs));
                }

                return results;
            }
        } catch (SQLException e) {
            throw new DataAccessException("query failed => " + sql, e);
        }
    }

    public <T> T queryForObject(final String sql, final RowMapper<T> rowMapper, final Object... args) {
        final List<T> results = query(sql, rowMapper, args);

        if (results.size() != 1) {
            throw new IncorrectResultSizeDataAccessException(results.size());
        }

        return results.get(0);
    }

    private void bind(final PreparedStatement ps, final Object[] args) throws SQLException {
        for (int i = 0; i < args.length; i++) {
            ps.setObject(i + 1, args[i]);
        }
    }
}
