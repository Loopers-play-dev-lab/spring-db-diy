package com.diy.framework.jdbc.datasource;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class ConnectionPool implements DataSource {

    private final BlockingQueue<Connection> queue;
    private final int timeoutMs;

    public ConnectionPool(DataSource dataSource, int count, int timeoutMs) {
        this.timeoutMs = timeoutMs;
        this.queue = new ArrayBlockingQueue<>(count);
        try {
            for (int i = 0; i < count; i++) {
                queue.add(dataSource.getConnection());
            }
        } catch (SQLException e) {
            closeAll();
            throw new RuntimeException(e);
        }
    }

    private void closeAll() {
        for (Connection con : queue) {
            try {
                con.close();
            } catch (SQLException e) {
                System.out.println("Failed to close connection");
            }
        }
    }

    public Connection getConnection() throws SQLException {
        try {
            Connection con = queue.poll(timeoutMs, TimeUnit.MILLISECONDS);
            if (con == null) {
                throw new SQLException("Connection pool is empty");
            }
            ConnectionHandler handler = new ConnectionHandler(con, this);
            Object proxy = Proxy.newProxyInstance(handler.getClass().getClassLoader(), new Class[]{Connection.class}, handler);
            return (Connection) proxy;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException(e);
        }
    }

    public boolean releaseConnection(Connection con) {
        return queue.offer(con);
    }
}
