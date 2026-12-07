package com.diy.app;

import org.h2.jdbc.JdbcConnection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

public class ConnectionPool {

    private static final int MAX_POOL_COUNT = 5;
    private static final int TIMEOUT_SEC = 5;

    private static Map<Integer, Connection> connections = new HashMap<>();
    private static Map<Integer, Boolean> isConnectedList = new HashMap<>();

    public void init(String url, String username, String password) throws SQLException {

        for (int i = 0; i < MAX_POOL_COUNT; i++) {
            PooledConnection connection = (PooledConnection) DriverManager.getConnection(url, username, password);
            connection.init(this, i);
            connections.put(i, connection);
            isConnectedList.put(i, false);
        }
    }

    public Connection getConnection() {
        for (int i = 0; i < isConnectedList.size(); i++) {
            Boolean isConnected = isConnectedList.get(i);
            if (isConnected == false) {
                isConnectedList.put(i, true);
                return connections.get(i);
            }
        }
        return null;
    }

    public void returnConnection(Integer number) {
        isConnectedList.put(number, false);
    }

}
