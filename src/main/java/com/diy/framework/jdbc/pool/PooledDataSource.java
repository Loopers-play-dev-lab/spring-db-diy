package com.diy.framework.jdbc.pool;

import com.diy.framework.jdbc.datasource.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.time.Duration;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class PooledDataSource implements DataSource {
    private final BlockingQueue<Connection> idleConnections;
    private final Duration connectionTimeout;

    public PooledDataSource(DataSource connectionFactory, int poolSize, Duration connectionTimeout)
            throws SQLException {
        this.idleConnections = new ArrayBlockingQueue<>(poolSize, true);
        this.connectionTimeout = connectionTimeout;
        for (int i = 0; i < poolSize; i++) {
            idleConnections.add(connectionFactory.getConnection());
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        Connection physical;
        try {
            physical = idleConnections.poll(connectionTimeout.toMillis(), TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("Interrupted while waiting for a connection", e);
        }
        if (physical == null) {
            throw new SQLTransientConnectionException(
                    "No connection available after " + connectionTimeout.toMillis() + " ms");
        }
        return PooledConnectionHandler.wrap(physical, this::release);
    }

    private void release(Connection physical) throws SQLException {
        if (!physical.getAutoCommit()) {
            physical.rollback();
            physical.setAutoCommit(true);
        }
        idleConnections.add(physical);
    }
}
