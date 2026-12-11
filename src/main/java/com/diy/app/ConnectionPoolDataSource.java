package com.diy.app;

import com.diy.framework.data.DataSource;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;

public class ConnectionPoolDataSource implements DataSource {

    public static final int POOL_SIZE = 20;

    private final BlockingQueue<Connection> pool = new ArrayBlockingQueue<>(POOL_SIZE);

    public ConnectionPoolDataSource(final DataSource delegate) throws SQLException {
        for (int i = 0; i < POOL_SIZE; i++) {

            final Connection target = delegate.getConnection();
            final Connection proxy = (Connection) Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    new PooledConnectionHandler(target, pool));

            pool.offer(proxy);
        }
    }

    @Override
    public Connection getConnection() {
        return pool.poll();
    }
}
