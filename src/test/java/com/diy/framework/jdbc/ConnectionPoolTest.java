package com.diy.framework.jdbc;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ConnectionPoolTest {

	private static final String URL = "jdbc:h2:mem:pooltest;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";

	@Test
	void connectionPoolTest() throws SQLException {
		final AtomicInteger count = new AtomicInteger();
		final DataSource ds = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
		final DataSource counting = () -> {
			count.incrementAndGet();
			return ds.getConnection();
		};

		ConnectionPool cp = new ConnectionPool(counting, 10,100);
		final Connection connection = cp.getConnection();
		assertThat(connection).isNotNull();
		assertThat(connection.isClosed()).isFalse();
		assertThat(count.get()).isEqualTo(10);
	}

	@Test
	@DisplayName("커넥션 pool고갈 테스트")
	void poolTest() throws SQLException {
		final DataSource ds = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
		final ConnectionPool cp = new ConnectionPool(ds, 2, 100);
		cp.getConnection();
		cp.getConnection();

		assertThatThrownBy(() -> cp.getConnection()).isInstanceOf(SQLException.class);
	}


	@Test
	void poolTest2() throws SQLException {
		final DataSource ds = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
		final ConnectionPool cp = new ConnectionPool(ds, 1, 100);
		final Connection cp_1 = cp.getConnection();
		cp_1.close();

		final Connection cp_2 = cp.getConnection();
		assertThat(cp_2.isClosed()).isFalse();

	}

	@Test
	void doubleCloseTest() throws SQLException {
		final DataSource ds = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
		final ConnectionPool cp = new ConnectionPool(ds, 2, 100);

		final Connection first = cp.getConnection();
		cp.getConnection();
		first.close();
		first.close();

		cp.getConnection();
		assertThatThrownBy(() -> cp.getConnection()).isInstanceOf(SQLException.class);
	}


	@Test
	void resetAutoCommitTest() throws SQLException {
		final DataSource ds = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
		final ConnectionPool cp = new ConnectionPool(ds, 1, 100);

		final Connection first = cp.getConnection();
		first.setAutoCommit(false);
		first.close();

		final Connection second = cp.getConnection();
		assertThat(second.getAutoCommit()).isTrue();
	}

	@Test
	void useAfterCloseTest() throws SQLException {
		final DataSource ds = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
		final ConnectionPool cp = new ConnectionPool(ds, 1, 100);

		final Connection connection = cp.getConnection();
		connection.close();

		assertThat(connection.isClosed()).isTrue();
		assertThatThrownBy(() -> connection.prepareStatement("select 1"))
			.isInstanceOf(SQLException.class);
	}
}