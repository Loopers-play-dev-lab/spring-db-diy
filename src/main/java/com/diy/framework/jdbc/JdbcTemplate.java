package com.diy.framework.jdbc;

import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Component
public class JdbcTemplate {

    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int update(String sql, Object... args) throws SQLException {
        PreparedStatementCreator creator = statementCreator(sql, args);

        try (Connection con = dataSource.getConnection();
             PreparedStatement pstmt = creator.createPreparedStatement(con)) {
            return pstmt.executeUpdate();
        }
    }

    public <T> List<T> query(
            String sql,
            RowMapper<T> rowMapper,
            Object... args
    ) throws SQLException {
        PreparedStatementCreator creator = statementCreator(sql, args);

        try (Connection con = dataSource.getConnection();
             PreparedStatement pstmt = creator.createPreparedStatement(con);
             ResultSet rs = pstmt.executeQuery()) {

            List<T> results = new ArrayList<>();
            while (rs.next()) {
                results.add(rowMapper.mapRow(rs));
            }
            return results;
        }
    }

    public <T> T queryForObject(
            String sql,
            RowMapper<T> rowMapper,
            Object... args
    ) throws SQLException {
        List<T> results = query(sql, rowMapper, args);

        if (results.size() != 1) {
            throw new SQLException("조회 결과가 한 건이 아닙니다: " + results.size());
        }
        return results.get(0);
    }

    private PreparedStatementCreator statementCreator(String sql, Object... args) {
        return con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            try {
                for (int i = 0; i < args.length; i++) {
                    pstmt.setObject(i + 1, args[i]);
                }
                return pstmt;
            } catch (SQLException e) {
                pstmt.close();
                throw e;
            }
        };
    }
}
