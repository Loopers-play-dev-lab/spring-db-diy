package com.diy.framework.jdbc.datasource;

import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DataSourcePerformanceTest {

	private static final String URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";
	private static final int COUNT = 1000;

	@Test
	@DisplayName("커넥션을 얻고 닫기를 반복하는 경우 DriverManagerDataSource와 DiyConnectionPool의 소요 시간을 출력한다")
	void comparePerformanceTest() throws SQLException {
		final DataSource driverManagerDataSource = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
		final DataSource connectionPool = new DiyConnectionPool(driverManagerDataSource, 10, 1000);
		// 워밍업 용도
		getRunningTime(driverManagerDataSource);
		getRunningTime(connectionPool);

		final long driverManagerNanos = getRunningTime(driverManagerDataSource);
		final long connectionPoolNanos = getRunningTime(connectionPool);

		System.out.printf("DriverManagerDataSource : %d회 %.2fms%n", COUNT, driverManagerNanos / 1_000_000.0);
		System.out.printf("DiyConnectionPool       : %d회 %.2fms%n", COUNT, connectionPoolNanos / 1_000_000.0);
		System.out.printf("속도 차이               : %.1f배%n", (double)driverManagerNanos / connectionPoolNanos);
	}

	private long getRunningTime(final DataSource dataSource) throws SQLException {
		final long start = System.nanoTime();

		for (int i = 0; i < COUNT; i++) {
			dataSource.getConnection().close();
		}
		return System.nanoTime() - start;
	}
}
