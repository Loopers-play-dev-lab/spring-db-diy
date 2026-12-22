package com.diy.app;

import java.sql.SQLException;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.ConnectionPool;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;
import com.diy.framework.transaction.DataSourceTransactionManager;
import com.diy.framework.transaction.PlatformTransactionManager;

@Component
public class DataSourceConfig {

	@Bean
	public DataSource dataSource() throws SQLException {

		return new ConnectionPool(
			new DriverManagerDataSource("jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1", "sa", ""),10,3000
		);
	}

	@Bean
	public JdbcTemplate jdbcTemplate(
		final DataSource dataSource
	) throws SQLException {
		return new JdbcTemplate(dataSource);
	}

	@Bean
	public NamedParameterJdbcTemplate namedParameterJdbcTemplate(
		final JdbcTemplate jdbcTemplate
	)throws  SQLException {
		return new NamedParameterJdbcTemplate(jdbcTemplate);
	}

	@Bean
	public PlatformTransactionManager transactionManager(
		final DataSource dataSource
	){
		return new DataSourceTransactionManager(dataSource);
	}
}
