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
    public int update(PreparedStatementCreator creator) throws SQLException {
        try (Connection con = dataSource.getConnection();
            PreparedStatement pstmt = creator.createPreparedStatement(con)) {
            return pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        }
    }
    
    // 다건 조회
    public <T> List<T> query(PreparedStatementCreator creator, RowMapper<T> rowMapper) throws SQLException {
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

    // 단건 조회
    public <T> T queryForObject(PreparedStatementCreator creator, RowMapper<T> rowMapper) throws SQLException {
        List<T> list = query(creator, rowMapper);
        if (list.isEmpty()) {
            throw new NoSuchElementException("조회 결과가 존재하지 않습니다.");
        }
        if (list.size() > 1) {
            throw new IllegalStateException("조회 결과가 단건이 아닌 " + list.size() + "건으로 다건 조회입니다.");
        }
        return list.get(0);
    }
}
