package com.diy.framework.jdbc.core;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;

import java.util.List;

@Component
public class JdbcTemplate {

    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public int update(String sql, Object... args) {
        PreparedStatementCreator psc = creator(sql, args);
        try (var con = dataSource.getConnection();
             var pstmt = psc.createPreparedStatement(con)) {
            return pstmt.executeUpdate();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) {
        PreparedStatementCreator psc = creator(sql, args);
        try (var con = dataSource.getConnection();
             var pstmt = psc.createPreparedStatement(con)) {
            try (var rs = pstmt.executeQuery()) {
                var results = new java.util.ArrayList<T>();
                while (rs.next()) {
                    results.add(rowMapper.mapRow(rs));
                }
                return results;
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public <T> T queryForObject(String sql, RowMapper<T> rowMapper, Object... args) {
        List<T> results = query(sql, rowMapper, args);
        if (results.isEmpty()) {
            return null;
        } else if (results.size() > 1) {
            throw new RuntimeException("Incorrect result size: expected 1, actual " + results.size());
        } else {
            return results.get(0);
        }
    }




    private PreparedStatementCreator creator(String sql, Object... args) {
        return connection -> {
            var pstmt = connection.prepareStatement(sql);
            for (int i = 0; i < args.length; i++) {
                pstmt.setObject(i + 1, args[i]);
            }
            return pstmt;
        };
    }



}
