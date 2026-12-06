package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

@Component
public class DataSourceConfig {

	@Bean
	public DataSource dataSource() {
		return new DriverManagerDataSource(
			ConnectionConst.URL,
			ConnectionConst.USERNAME,
			ConnectionConst.PASSWORD
		);
	}
}
