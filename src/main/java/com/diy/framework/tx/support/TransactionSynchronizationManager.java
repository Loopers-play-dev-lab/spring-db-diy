package com.diy.framework.tx.support;

import com.diy.framework.jdbc.datasource.DataSource;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

/**
 * 현재 스레드에서 진행 중인 트랜잭션의 커넥션을 dataSource 별로 보관
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class TransactionSynchronizationManager {

    private static final ThreadLocal<Map<DataSource, Connection>> resources = new ThreadLocal<>();

    public static Connection getResource(DataSource key) {
        Map<DataSource, Connection> map = resources.get();
        if (map == null) {
            return null;
        }

        return map.get(key);
    }

    public static void bindResource(DataSource key, Connection con) {
        Map<DataSource, Connection> map = resources.get();
        if (map == null) {
            map = new HashMap<>();
            resources.set(map);
        }

        if (map.putIfAbsent(key, con) != null) {
            throw new IllegalStateException("이미 현재 스레드에 트랜잭션 커넥션이 바인딩되어 있습니다.");
        }
    }
    
    public static Connection unbindResource(DataSource key) {
        Map<DataSource, Connection> map = resources.get();
        if (map == null) {
            return null;
        }

        Connection con = map.remove(key);
        if (map.isEmpty()) {
            resources.remove(); // 스레드 재사용 시 이전 값이 남아있지 않도록 스레드로컬 자체 제거
        }

        return con;
    }
}
