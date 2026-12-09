package com.diy.framework.jdbc;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.jdbc.datasource.pool.DataSourceConnectionPool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static com.diy.framework.jdbc.datasource.pool.DataSourceConnectionPool.DB_CONNECTION_ACQUISITION_TIMED_OUT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DataSourceConnectionPoolTest {

    public static final int TIME_OUT_MILLIS = 1000;
    DataSource dataSource;

    @BeforeEach
    void setUp() {
        dataSource = new DriverManagerDataSource();
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 5, 10})
    @DisplayName("지정한 개수만큼 서로 다른 커넥션을 획득할 수 있다.")
    void createConnections(int poolSize) throws SQLException, InterruptedException {
        DataSourceConnectionPool pool = new DataSourceConnectionPool(dataSource, poolSize);
        List<Connection> connections = new ArrayList<>();

        try {
            for (int i = 0; i < poolSize; i++) {
                connections.add(pool.getConnection());
            }

            assertThat(connections)
                    .hasSize(poolSize)
                    .doesNotContainNull()
                    .doesNotHaveDuplicates();
        } finally {
            connections.forEach(pool::release);
            pool.tearDown();
        }
    }

    @Test
    @DisplayName("반납한 커넥션을 다시 획득할 수 있다.")
    void releaseAndGetConnection() throws SQLException, InterruptedException {
        DataSourceConnectionPool pool = new DataSourceConnectionPool(dataSource, 1);
        Connection connection = pool.getConnection();
        pool.release(connection);

        Connection reconnected = pool.getConnection();

        assertThat(reconnected)
                .isSameAs(connection);
    }

    @Test
    @DisplayName("커넥션이 고갈되면 대기하고, 반납되면 획득한다.")
    void getConnectionWhenReleased() throws SQLException, InterruptedException, ExecutionException, TimeoutException {
        DataSourceConnectionPool pool = new DataSourceConnectionPool(dataSource, 1, Duration.ofMillis(TIME_OUT_MILLIS));
        Connection connection = pool.getConnection();

        ExecutorService executor = Executors.newSingleThreadExecutor();

        CountDownLatch started = new CountDownLatch(1);
        boolean released = false;

        try {
            // 다른 스레드에서 커넥션 획득 시도
            Future<Connection> future = executor.submit(() -> {
                started.countDown();

                Connection acquired = pool.getConnection();
                pool.release(acquired);

                return acquired;
            });

            // 작업 시작할 때까지 2초 대기, CountDownLatch의 카운트가 0이 되면 true 반환
            assertThat(started.await(2, TimeUnit.SECONDS))
                    .isTrue();

            // 100ms 뒤에는 아직 커넥션이 반납되지 않으므로 Timeout 발생
            assertThatThrownBy(() -> future.get(100, TimeUnit.MILLISECONDS))
                    .isInstanceOf(TimeoutException.class);

            // 기존 커넥션 반납
            pool.release(connection);
            released = true;

            // 대기하던 스레드가 커넥션 획득
            Connection acquired = future.get(1, TimeUnit.SECONDS);
            assertThat(acquired).isSameAs(connection);
        } finally {
            executor.shutdownNow();
            executor.awaitTermination(5, TimeUnit.SECONDS);

            if (!released) {
                pool.release(connection);
            }
            pool.tearDown();
        }

    }

    @Test
    @DisplayName("커넥션이 고갈되고 제한 시간 내에 커넥션을 반납되지 못하면 예외가 발생한다.")
    void getConnectionTimeout() throws SQLException, InterruptedException {
        DataSourceConnectionPool pool = new DataSourceConnectionPool(dataSource, 1, Duration.ofMillis(TIME_OUT_MILLIS));
        Connection connection = pool.getConnection();

        try {
            long start = System.nanoTime();

            assertThatThrownBy(() -> pool.getConnection())
                    .isInstanceOf(SQLException.class)
                    .hasMessage(DB_CONNECTION_ACQUISITION_TIMED_OUT);

            Duration elapsed = Duration.ofNanos(System.nanoTime() - start);
            assertThat(elapsed).isGreaterThanOrEqualTo(Duration.ofMillis(TIME_OUT_MILLIS));
        } finally {
            pool.release(connection);
            pool.tearDown();
        }
    }

    @Test
    @DisplayName("종료 시 풀에 반납된 커넥션을 모두 닫는다.")
    void tearDown() throws SQLException, InterruptedException {
        DataSourceConnectionPool pool = new DataSourceConnectionPool(dataSource, 1);
        Connection connection = pool.getConnection();
        pool.release(connection);

        pool.tearDown();

        assertThat(connection.isClosed()).isTrue();
    }
}