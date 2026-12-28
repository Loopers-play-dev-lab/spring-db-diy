package com.diy.framework.data.transaction;

import com.diy.framework.data.DataSource;

import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

public class TransactionSynchronizationManager {

    private static final ThreadLocal<Map<DataSource, Connection>> resources = ThreadLocal.withInitial(HashMap::new);

    /**
     * 트랜잭션 시작 시
     */
    public static void bindResource(final DataSource dataSource, final Connection connection) {
        resources.get().put(dataSource, connection);
    }

    public static Connection getResource(final DataSource dataSource) {
        return resources.get().get(dataSource);
    }

    /**
     * 트랜잭션 종료 시 해당 커넥션을 제거
     */
    public static void unbindResource(final DataSource dataSource) {
        Map<DataSource, Connection> map = resources.get();
        map.remove(dataSource);

        if (map.isEmpty()) {
            resources.remove();
        }
    }
}
