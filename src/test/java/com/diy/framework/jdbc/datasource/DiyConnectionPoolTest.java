package com.diy.framework.jdbc.datasource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.SQLTransientConnectionException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DiyConnectionPoolTest {

	private static final String URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";
	private static final long TIMEOUT_MILLIS = 500;

	private final DataSource driverManagerDataSource = new DriverManagerDataSource(URL, USERNAME, PASSWORD);

	@Nested
	@DisplayName("DiyConnectionPool - getConnection")
	class GetConnection {

		@Test
		@DisplayName("커넥션 풀에 커넥션이 고갈된 경우 SQLTransientConnectionException 예외가 발생한다")
		void timeoutTest() throws SQLException {
			final DiyConnectionPool connectionPool = new DiyConnectionPool(driverManagerDataSource, 1, TIMEOUT_MILLIS);
			connectionPool.getConnection();

			assertThatThrownBy(connectionPool::getConnection)
				.isInstanceOf(SQLTransientConnectionException.class)
				.hasMessage("사용 가능한 커넥션이 없습니다.");
		}

		@Test
		@DisplayName("커넥션 풀에 커넥션이 고갈됐지만 타임아웃 전에 반납되는 경우 대기후 커넥션을 빌린다")
		void waitAndBorrowTest() throws Exception {
			final DiyConnectionPool connectionPool = new DiyConnectionPool(driverManagerDataSource, 1, TIMEOUT_MILLIS);
			final Connection connection = connectionPool.getConnection();

			try (ExecutorService executor = Executors.newSingleThreadExecutor()) {
				executor.submit(() -> {
					Thread.sleep(100);
					connection.close();
					return null;
				});

				assertThat(connectionPool.getConnection()).isNotNull();
			}
		}
	}

	@Nested
	@DisplayName("DiyConnectionPool - 주요 동작")
	class BorrowedConnection {

		@Test
		@DisplayName("커넥션을 닫는 경우 원본 커넥션은 닫히지 않고 풀에 반납된다")
		void closeTest() throws SQLException {
			final DiyConnectionPool connectionPool = new DiyConnectionPool(driverManagerDataSource, 1, TIMEOUT_MILLIS);

			connectionPool.getConnection().close();

			try (Connection con = connectionPool.getConnection()) {
				assertThat(con.isClosed()).isFalse();
			}
		}

		@Test
		@DisplayName("여러 스레드가 같은 커넥션을 동시에 100번 닫는 경우 풀에 한 번만 반납된다")
		void closeConcurrentlyTest() throws SQLException {
			final DiyConnectionPool connectionPool = new DiyConnectionPool(driverManagerDataSource, 2, TIMEOUT_MILLIS);
			final Connection connection = connectionPool.getConnection();
			connectionPool.getConnection();
			final CountDownLatch startLatch = new CountDownLatch(1);

			try (ExecutorService executor = Executors.newFixedThreadPool(100)) {
				for (int i = 0; i < 100; i++) {
					executor.submit(() -> {
						startLatch.await();
						connection.close();
						return null;
					});
				}
				startLatch.countDown();
			}

			connectionPool.getConnection();
			assertThatThrownBy(connectionPool::getConnection)
				.isInstanceOf(SQLTransientConnectionException.class);
		}
	}
}
