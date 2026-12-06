package com.diy.app;

import java.sql.SQLException;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

@Component
public class DataSourceConfig {

	private static final int POOL_SIZE = 10;
	private static final long CONNECTION_TIMEOUT_MILLIS = 30_000;

	@Bean
	public DataSource dataSource() throws SQLException {
		final DataSource driverManagerDataSource = new DriverManagerDataSource(
			ConnectionConst.URL,
			ConnectionConst.USERNAME,
			ConnectionConst.PASSWORD
		);

		return new DiyConnectionPool(driverManagerDataSource, POOL_SIZE, CONNECTION_TIMEOUT_MILLIS);
	}
}
