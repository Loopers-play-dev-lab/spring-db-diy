package com.diy.framework.jdbc;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicBoolean;

public class PooledDataSource implements DataSource {

    private final DataSource delegate;
    private final BlockingQueue<Connection> pool;
    private final int maxPoolSize;
    private final long connectionTimeoutMs;
    private final AtomicInteger totalConnections = new AtomicInteger();

    public PooledDataSource(
            DataSource dataSource,
            int poolSize,
            long connectionTimeoutMs
    ) throws SQLException {
        this.delegate = dataSource;
        this.pool = new ArrayBlockingQueue<>(poolSize);
        this.maxPoolSize = poolSize;
        this.connectionTimeoutMs = connectionTimeoutMs;

        for (int i = 0; i < poolSize; i++) {
            pool.add(dataSource.getConnection());
            totalConnections.incrementAndGet();
        }
    }

    @Override
    public Connection getConnection() throws SQLException {
        long deadline = System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(connectionTimeoutMs);
        while (true) {
            Connection physicalConnection = pool.poll();
            if (physicalConnection != null) {
                return wrap(physicalConnection);
            }

            if (reserveConnectionSlot()) {
                try {
                    return wrap(delegate.getConnection());
                } catch (SQLException e) {
                    totalConnections.decrementAndGet();
                    throw e;
                }
            }

            long remainingNanos = deadline - System.nanoTime();
            if (remainingNanos <= 0) {
                throw new SQLException("커넥션 풀 대기 시간이 초과되었습니다.");
            }
            try {
                physicalConnection = pool.poll(remainingNanos, TimeUnit.NANOSECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new SQLException("커넥션 대기가 중단되었습니다.", e);
            }
            if (physicalConnection == null) {
                throw new SQLException("커넥션 풀 대기 시간이 초과되었습니다.");
            }
            return wrap(physicalConnection);
        }
    }

    @Override
    public void discardConnection(Connection connection) throws SQLException {
        if (Proxy.isProxyClass(connection.getClass())) {
            InvocationHandler handler = Proxy.getInvocationHandler(connection);
            if (handler instanceof PooledConnectionHandler pooledHandler) {
                pooledHandler.discard();
                return;
            }
        }
        connection.close();
    }

    private boolean reserveConnectionSlot() {
        while (true) {
            int current = totalConnections.get();
            if (current >= maxPoolSize) {
                return false;
            }
            if (totalConnections.compareAndSet(current, current + 1)) {
                return true;
            }
        }
    }

    private Connection wrap(Connection physicalConnection) {
        PooledConnectionHandler handler = new PooledConnectionHandler(physicalConnection);
        return (Connection) Proxy.newProxyInstance(
                Connection.class.getClassLoader(),
                new Class<?>[]{Connection.class},
                handler
        );
    }

    private final class PooledConnectionHandler implements InvocationHandler {
        private final Connection physicalConnection;
        private final AtomicBoolean returned = new AtomicBoolean(false);

        private PooledConnectionHandler(Connection physicalConnection) {
            this.physicalConnection = physicalConnection;
        }

        @Override
        public Object invoke(Object proxy, java.lang.reflect.Method method, Object[] args) throws Throwable {
            if (method.getName().equals("close") && method.getParameterCount() == 0) {
                if (returned.compareAndSet(false, true) && !pool.offer(physicalConnection)) {
                    totalConnections.decrementAndGet();
                    physicalConnection.close();
                }
                return null;
            }

            if (method.getName().equals("isClosed") && method.getParameterCount() == 0) {
                return returned.get() || physicalConnection.isClosed();
            }

            if (returned.get()) {
                throw new SQLException("이미 풀에 반환된 커넥션입니다.");
            }

            try {
                return method.invoke(physicalConnection, args);
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }

        private void discard() throws SQLException {
            if (!returned.compareAndSet(false, true)) {
                throw new SQLException("이미 풀에 반환된 커넥션은 폐기할 수 없습니다.");
            }

            SQLException failure = null;
            try {
                physicalConnection.close();
            } catch (SQLException e) {
                failure = e;
            } finally {
                totalConnections.decrementAndGet();
            }

            if (failure != null) {
                throw failure;
            }
        }
    }
}
