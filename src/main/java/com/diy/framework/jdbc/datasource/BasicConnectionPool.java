package com.diy.framework.jdbc.datasource;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class BasicConnectionPool implements DataSource {

    private static final int POOL_SIZE = 20;

    private final BlockingQueue<Connection> pool = new ArrayBlockingQueue<>(POOL_SIZE);

    public BasicConnectionPool(final DataSource dataSource) throws SQLException {
        for (int i = 0; i < POOL_SIZE; i++) {
            final Connection target = dataSource.getConnection();
            final Connection proxy = (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[] { Connection.class },
                new ConnectionPoolHandler(target, pool)
            );

            pool.offer(proxy);
        }
    }

    @Override
    public Connection getConnection() {
        return pool.poll();
    }
}
