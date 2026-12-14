package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.datasource.DataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Slf4j
@RequiredArgsConstructor
public class JdbcTemplate {

    private final DataSource dataSource;

    // 저장, 수정, 삭제
    public int update(String sql, Object... args) throws SQLException {
        return update(con -> createPreparedStatement(con, sql, args));
    }

    // 다건 조회
    public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) throws SQLException {
        return query(con -> createPreparedStatement(con, sql, args), rowMapper);
    }

    // 단건 조회
    public <T> T queryForObject(String sql, RowMapper<T> rowMapper, Object... args) throws SQLException {
        List<T> list = query(sql, rowMapper, args);
        if (list.isEmpty()) {
            throw new NoSuchElementException("조회 결과가 존재하지 않습니다.");
        }
        if (list.size() > 1) {
            throw new IllegalStateException("조회 결과가 단건이 아닌 " + list.size() + "건으로 다건 조회입니다.");
        }
        return list.get(0);
    }

    private int update(PreparedStatementCreator creator) throws SQLException {
        try (Connection con = dataSource.getConnection();
            PreparedStatement pstmt = creator.createPreparedStatement(con)) {
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        }
    }

    private <T> List<T> query(PreparedStatementCreator creator, RowMapper<T> rowMapper) throws SQLException {
        try (Connection con = dataSource.getConnection();
            PreparedStatement pstmt = creator.createPreparedStatement(con);
            ResultSet rs = pstmt.executeQuery()) {
            List<T> list = new ArrayList<>();
            int rowNum = 0;
            while (rs.next()) {
                list.add(rowMapper.mapRow(rs, rowNum++));
            }
            return list;
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        }
    }

    private PreparedStatement createPreparedStatement(Connection con, String sql, Object... args) throws SQLException {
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
    }

}
