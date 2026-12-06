package com.diy.app.config;

import com.diy.app.datasource.DataSource;
import com.diy.app.datasource.PooledDataSource;
import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

import java.sql.SQLException;


@Component
public class JdbcConfig {
  @Bean
  public DataSource dataSource() throws SQLException {
    return new PooledDataSource(
      "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
      "sa",
      "",
      5,
      1000
    );
  }
}
