package com.diy.framework.transaction.support;

import com.diy.framework.jdbc.datasource.DataSource;
import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

public abstract class TransactionSynchronizationManager {
    private static final ThreadLocal<Map<DataSource, Connection>> resources = new ThreadLocal<>();

    public static Connection getResource(DataSource dataSource) {
        Map<DataSource, Connection> map = resources.get();
        if (map == null) {
            return null;
        }
        return map.get(dataSource);
    }

    public static void bindResource(DataSource dataSource, Connection con) {
        Map<DataSource, Connection> map = resources.get();
        if (map == null) {
            map = new HashMap<>();
            resources.set(map);
        }
        map.put(dataSource, con);
    }

    public static Connection unbindResource(DataSource dataSource) {
        Map<DataSource, Connection> map = resources.get();
        if (map == null) {
            return null;
        }
        Connection con = map.remove(dataSource);
        if (map.isEmpty()) {
            resources.remove();
        }
        return con;
    }
}
