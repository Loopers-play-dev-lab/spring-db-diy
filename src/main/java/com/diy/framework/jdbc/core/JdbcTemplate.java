package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.DataAccessException;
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
    public int update(String sql, Object... args) {
        return execute(preparedStatementCreator(sql, args), PreparedStatement::executeUpdate);
    }

    public int update(Connection con, String sql, Object... args) {
        return execute(con, preparedStatementCreator(sql, args), PreparedStatement::executeUpdate);
    }

    // 다건 조회
    public <T> List<T> query(String sql, RowMapper<T> rowMapper, Object... args) {
        return execute(preparedStatementCreator(sql, args), pstmt -> {
            try (ResultSet rs = pstmt.executeQuery()) {
                List<T> list = new ArrayList<>();
                int rowNum = 0;
                while (rs.next()) {
                    list.add(rowMapper.mapRow(rs, rowNum++));
                }
                return list;
            }
        });
    }

    public <T> List<T> query(Connection con, String sql, RowMapper<T> rowMapper, Object... args) {
        return execute(con, preparedStatementCreator(sql, args), pstmt -> {
            try (ResultSet rs = pstmt.executeQuery()) {
                List<T> list = new ArrayList<>();
                int rowNum = 0;
                while (rs.next()) {
                    list.add(rowMapper.mapRow(rs, rowNum++));
                }
                return list;
            }
        });
    }

    // 단건 조회
    public <T> T queryForObject(String sql, RowMapper<T> rowMapper, Object... args) {
        List<T> list = query(sql, rowMapper, args);
        if (list.isEmpty()) {
            throw new NoSuchElementException("조회 결과가 존재하지 않습니다.");
        }
        if (list.size() > 1) {
            throw new IllegalStateException("조회 결과가 단건이 아닌 " + list.size() + "건으로 다건 조회입니다.");
        }
        return list.getFirst();
    }

    public <T> T queryForObject(Connection con, String sql, RowMapper<T> rowMapper, Object... args) {
        List<T> list = query(con, sql, rowMapper, args);
        if (list.isEmpty()) {
            throw new NoSuchElementException("조회 결과가 존재하지 않습니다.");
        }
        if (list.size() > 1) {
            throw new IllegalStateException("조회 결과가 단건이 아닌 " + list.size() + "건으로 다건 조회입니다.");
        }
        return list.getFirst();
    }

    private PreparedStatementCreator preparedStatementCreator(String sql, Object[] args) {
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

    // 커넥션 직접 얻고, 닫음
    private <T> T execute(PreparedStatementCreator creator, PreparedStatementCallback<T> action) {
        try (Connection con = dataSource.getConnection();
            PreparedStatement pstmt = creator.createPreparedStatement(con)) {
            return action.doInPreparedStatement(pstmt);
        } catch (SQLException e) {
            throw new DataAccessException("SQL 실행 중 오류가 발생했습니다.", e);
        }
    }

    // 커넥션을 파라미터로 전달받아 사용 후 커넥션 닫지 않음
    private <T> T execute(Connection con, PreparedStatementCreator creator, PreparedStatementCallback<T> action) {
        try (PreparedStatement pstmt = creator.createPreparedStatement(con)) {
            return action.doInPreparedStatement(pstmt);
        } catch (SQLException e) {
            throw new DataAccessException("SQL 실행 중 오류가 발생했습니다.", e);
        }
    }

}
