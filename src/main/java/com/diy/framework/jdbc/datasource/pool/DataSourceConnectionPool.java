package com.diy.framework.jdbc.datasource.pool;

import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTimeoutException;
import java.time.Duration;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;

public class DataSourceConnectionPool implements ConnectionPool {

    private static final int DEFAULT_POOL_SIZE = 50;
    public static final Duration DEFAULT_TIME_OUT = Duration.ofSeconds(15);
    public static final String DB_CONNECTION_ACQUISITION_TIMED_OUT = "DB Connection acquisition timed out";

    DataSource dataSource;
    private BlockingQueue<Connection> queue;
    private final Duration timeOutDuration;

    public DataSourceConnectionPool(DataSource dataSource) throws SQLException {
        this(dataSource, DEFAULT_POOL_SIZE, DEFAULT_TIME_OUT);
    }

    public DataSourceConnectionPool(DataSource dataSource, int poolSize) throws SQLException {
        this(dataSource, poolSize, DEFAULT_TIME_OUT);
    }

    public DataSourceConnectionPool(
            DataSource dataSource,
            int poolSize,
            Duration timeOutDuration
    ) throws SQLException {
        if (dataSource == null) {
            throw new NullPointerException();
        }
        this.queue = new ArrayBlockingQueue<>(poolSize);
        this.dataSource = dataSource;
        this.timeOutDuration = timeOutDuration;

        for (int i = 0; i < poolSize; i++) {
            queue.add(dataSource.getConnection());
        }
    }

    /**
     * 커넥션 획득
     * @return
     * @throws RuntimeException
     */
    @Override
    public Connection getConnection() throws InterruptedException, SQLException {
        // 받을 수 있을 때까지 대기
        Connection connection = queue.poll(this.timeOutDuration.toMillis(), TimeUnit.MILLISECONDS);

        if (connection == null) {
            throw new SQLTimeoutException(DB_CONNECTION_ACQUISITION_TIMED_OUT);
        }

        return connection;
    }

    /**
     * 커넥션 반환
     * @throws SQLException
     */
    @Override
    public void release(Connection connection) {
        if (!queue.offer(connection)) {
            throw new IllegalStateException("DB Connection is full");
        }
    }

    /**
     * 애플리케이션 종료 시 커넥션 반환
     *
     * @throws SQLException
     */
    @Override
    public void tearDown() throws SQLException {
        Connection connection;

        while ((connection = queue.poll()) != null) {
            connection.close();
        }
    }
}
