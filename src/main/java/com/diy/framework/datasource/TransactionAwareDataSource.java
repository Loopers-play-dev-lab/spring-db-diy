package com.diy.framework.datasource;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * 트랜잭션 중인 스레드에는 같은 커넥션을 돌려준다. 그 밖에는 대상 DataSource 에 그대로 맡긴다.
 */
public class TransactionAwareDataSource implements DataSource {

    private final DataSource target;
    private final ThreadLocal<Connection> boundConnection = new ThreadLocal<>();

    public TransactionAwareDataSource(final DataSource target) {
        this.target = target;
    }

    @Override
    public Connection getConnection() throws SQLException {
        final Connection bound = boundConnection.get();
        return bound == null ? target.getConnection() : ignoreClose(bound);
    }

    public boolean isBound() {
        return boundConnection.get() != null;
    }

    /** 새 커넥션을 현재 스레드에 묶는다. 닫는 것과 unbind 는 호출한 쪽의 책임이다. */
    public Connection bind() throws SQLException {
        final Connection connection = target.getConnection();
        boundConnection.set(connection);
        return connection;
    }

    public void unbind() {
        boundConnection.remove();
    }

    /** 빌려 간 쪽이 close 해도 트랜잭션이 끝날 때까지 커넥션을 유지한다. */
    private Connection ignoreClose(final Connection connection) {
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("close")) {
                        return null;
                    }
                    try {
                        return method.invoke(connection, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }
}
