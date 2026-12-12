package com.diy.app;

import java.sql.SQLException;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.ConnectionPool;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;

@Component
public class DataSourceConfig {

	@Bean
	public DataSource dataSource() throws SQLException {

		return new ConnectionPool(
			new DriverManagerDataSource("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", ""),10,3000
		);
	}
}
