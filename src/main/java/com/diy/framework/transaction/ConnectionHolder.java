package com.diy.framework.transaction;

import java.sql.Connection;

public class ConnectionHolder {
    private static final ThreadLocal<Connection> holder = new ThreadLocal<>();

    public ConnectionHolder() {
    }


    public static void bind(Connection con) {
        holder.set(con);
    }

    public static Connection get() {
        return holder.get();
    }

    public static void unbind() {
        holder.remove();
    }
}
