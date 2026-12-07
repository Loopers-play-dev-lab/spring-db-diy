package com.diy.framework.jdbc.connection;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

@Component
public class ConnectionPool implements DataSource{
    ArrayBlockingQueue<Connection> pool;

    public ConnectionPool() throws SQLException {
        int initCount = 10;
        pool = new ArrayBlockingQueue<>(initCount);
        for(int i = 1; i <= initCount; i++){
            pool.offer(new DriverManagerDataSource().getConnection());
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        try {
            Connection con = pool.poll(3, TimeUnit.SECONDS);

            if (con == null) {
                throw new SQLException("커넥션 획득 시간 초과");
            }
            return new ConnectionWrapper(con, pool);
        } catch (InterruptedException e) {
            throw new SQLException(e);
        }
    }

    public int getConnectionPoolSize(){
        return pool.size();
    }
}
