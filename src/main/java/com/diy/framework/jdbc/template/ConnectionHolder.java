package com.diy.framework.jdbc.template;

import java.sql.Connection;

public class ConnectionHolder {

    private static final ThreadLocal<Connection> connectionHolder = new ThreadLocal<>();

    public static Connection getConnection() {
        return connectionHolder.get();
    }

    public static void setConnection(Connection connection) {
        connectionHolder.set(connection);
    }

    public static void clearConnection() {
        connectionHolder.remove();
    }

}
