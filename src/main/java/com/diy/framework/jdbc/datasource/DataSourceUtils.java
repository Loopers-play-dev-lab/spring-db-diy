package com.diy.framework.jdbc.datasource;

import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.tx.support.TransactionSynchronizationManager;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.SQLException;

@Slf4j
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class DataSourceUtils {

    /**
     * 트랜잭션 커넥션이 있으면 반환, 없으면 새 커넥션 반환
     */
    public static Connection getConnection(DataSource dataSource) {
        ConnectionHolder holder = (ConnectionHolder) TransactionSynchronizationManager.getResource(dataSource);
        if (holder != null) {
            return holder.getConnection();
        }

        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("커넥션을 얻지 못했습니다.", e);
        }
    }

    /**
     * 트랜잭션 커넥션이면 닫지 않고, 아니면 닫음
     */
    public static void releaseConnection(Connection con, DataSource dataSource) {
        if (con == null) {
            return;
        }

        ConnectionHolder holder = (ConnectionHolder) TransactionSynchronizationManager.getResource(dataSource);
        if (holder != null && holder.getConnection() == con) {
            return;
        }

        try {
            con.close();
        } catch (SQLException e) {
            log.error("커넥션을 닫는 중 오류가 발생했습니다.", e);
        }
    }

}
