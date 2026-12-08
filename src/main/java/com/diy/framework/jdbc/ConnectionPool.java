package com.diy.framework.jdbc;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class ConnectionPool implements DataSource {

    private final BlockingQueue<Connection> idleConnections;
    private final long timeoutMillis;

    public ConnectionPool(final DataSource connectionFactory, final int poolSize, final long timeoutMillis) {
        if (poolSize <= 0) {
            throw new IllegalArgumentException("invalid pool size => " + poolSize);
        }

        this.idleConnections = new ArrayBlockingQueue<>(poolSize);
        this.timeoutMillis = timeoutMillis;

        for (int i = 0; i < poolSize; i++) {
            idleConnections.offer(createConnection(connectionFactory));
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        final Connection connection;

        try {
            connection = idleConnections.poll(timeoutMillis, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("interrupted", e);
        }

        if (connection == null) {
            throw new SQLException("connection timeout");
        }

        return wrap(connection);
    }

    public int availableCount() {
        return idleConnections.size();
    }

    void release(final Connection connection) {
        idleConnections.offer(connection);
    }

    private Connection wrap(final Connection connection) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                new PooledConnectionHandler(connection, this)
        );
    }

    private Connection createConnection(final DataSource connectionFactory) {
        try {
            return connectionFactory.getConnection();
        } catch (SQLException e) {
            closeAllIdle();
            throw new IllegalStateException("pool init failed", e);
        }
    }

    private void closeAllIdle() {
        Connection connection;
        while ((connection = idleConnections.poll()) != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                System.out.println("connection close error => " + e.getMessage());
            }
        }
    }
}
