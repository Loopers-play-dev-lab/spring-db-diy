package com.diy.app;

import java.sql.SQLException;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceTransactionManager;
import com.diy.framework.jdbc.datasource.DiyConnectionPool;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.transaction.PlatformTransactionManager;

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

	@Bean
	public PlatformTransactionManager transactionManager(final DataSource dataSource) {
		return new DataSourceTransactionManager(dataSource);
	}
}
