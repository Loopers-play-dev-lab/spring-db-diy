package com.diy.framework.jdbc;

import com.mysql.cj.jdbc.ConnectionImpl;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.LinkedList;
import java.util.Queue;

public class SimpleConnectionPool {
    private static Queue<Connection> pool = new LinkedList<>();

    // 애플리케이션 시작 시 미리 생성
    public SimpleConnectionPool(int poolSize) throws SQLException {
        for (int i = 0; i < poolSize; i++) {
            pool.add(createNewConnection());
        }
    }

    private Connection createNewConnection() throws SQLException {
        DataSource conn = new DataSourceImpl();
        return conn.getConnection();
    }

    // 커넥션 빌려주기
    public static Connection getConnection() throws SQLException {
        if (pool.isEmpty()) {
            throw new SQLException("커넥션 풀이 비었습니다.");
        }
        return pool.poll();
    }

    // 커넥션 반납
    public static void returnConnection(Connection conn) {
        pool.offer(conn);
    }
}
