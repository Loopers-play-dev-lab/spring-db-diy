package com.diy.framework.jdbc;

import com.diy.framework.context.annotation.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;


@Component
public class ConnectionPoolDataSource implements DataSource {
    private final DataSource driverManagerDataSource;
    private ArrayBlockingQueue<Connection> connectionPool;
    private int TIMEOUT_SECONDS = 3;

    public ConnectionPoolDataSource() throws SQLException {
        this.driverManagerDataSource = new DriverManagerDataSource();
        initializeConnectionPool(3);
    }

    // 풀 초기화
    public void initializeConnectionPool(int poolSize) throws SQLException {
        connectionPool = new ArrayBlockingQueue<>(poolSize);

        try {
            for (int i=0; i<poolSize; i++) {
                Connection con = driverManagerDataSource.getConnection();
                connectionPool.add(con);
            }
        } catch (Exception e) {
            Connection con;

            while ((con = connectionPool.poll()) != null) {
                try {
                    con.close();
                } catch (Exception closeException) {
                    e.addSuppressed(closeException);
                }
            }

            throw e;
        }
    }

    // 대여
    @Override
    public Connection getConnection() throws SQLException {
        try {
            Connection con = connectionPool.poll(TIMEOUT_SECONDS, TimeUnit.SECONDS);

            if (con == null) {
                throw new SQLException("커넥션 대여 시간 초과");
            }

            return (Connection) Proxy.newProxyInstance(
                    Connection.class.getClassLoader(),
                    new Class<?>[]{Connection.class},
                    (proxy, method, args) -> {
                        if (method.getName().equals("close")) {
                            returnConnection(con);
                            return null;
                        }

                        try {
                            return method.invoke(con, args);
                        } catch (InvocationTargetException e) {
                            throw e.getCause();
                        }
                    }
            );
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new SQLException("커넥션 대여 중 인터럽트 발생", e);
        }
    }

    // 반납
    public void returnConnection(Connection connection) throws SQLException {
        if(!connectionPool.offer(connection)){
            throw new SQLException("커넥션 풀이 가득참");
        }
    }
}
