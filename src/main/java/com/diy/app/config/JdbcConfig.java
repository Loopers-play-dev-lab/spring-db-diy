package com.diy.app.config;

import com.diy.app.datasource.DataSource;
import com.diy.app.datasource.DriverManagerDataSource;
import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;


@Component
public class JdbcConfig {
  @Bean
  public DataSource dataSource() {
    return new DriverManagerDataSource(
      "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
      "sa",
      ""
    );
  }
}