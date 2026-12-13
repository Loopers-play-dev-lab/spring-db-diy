package com.diy.framework.jdbc.datasource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class BasicConnectionPool implements DataSource {

    private final List<Connection> connectionPool;
    private final List<Connection> usedConnections = new ArrayList<>();

    private BasicConnectionPool(final List<Connection> connectionPool) {
        this.connectionPool = connectionPool;
    }

    public static BasicConnectionPool create(
            final String url, final String username, final String password, final int poolSize) throws SQLException {
        final List<Connection> pool = new ArrayList<>(poolSize);
        for (int i = 0; i < poolSize; i++) {
            pool.add(DriverManager.getConnection(url, username, password));
        }

        return new BasicConnectionPool(pool);
    }

    @Override
    public synchronized Connection getConnection() throws SQLException {
        if (connectionPool.isEmpty()) {
            throw new SQLException("사용 가능한 커넥션이 없습니다. (사용 중: " + usedConnections.size() + ")");
        }

        final Connection connection = connectionPool.removeLast();
        usedConnections.add(connection);
        return connection;
    }

    public synchronized boolean releaseConnection(final Connection connection) {
        if (!usedConnections.remove(connection)) {
            return false;
        }
        connectionPool.add(connection);
        return true;
    }

    public synchronized int getSize() {
        return connectionPool.size() + usedConnections.size();
    }

    public synchronized int getAvailableCount() {
        return connectionPool.size();
    }

    public synchronized void shutdown() throws SQLException {
        usedConnections.forEach(connectionPool::add);
        usedConnections.clear();
        for (final Connection connection : connectionPool) {
            connection.close();
        }
        connectionPool.clear();
    }
}
