package com.diy.app.config;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;
import com.diy.framework.jdbc.JdbcConnectionHolder;
import com.diy.framework.jdbc.PooledDataSource;
import com.diy.framework.jdbc.TransactionContextDataSource;
import com.diy.framework.transaction.TransactionManager;
import com.diy.framework.transaction.TransactionTemplate;
import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

import java.sql.SQLException;


@Component
public class JdbcConfig {
  @Bean
  public DataSource dataSource(JdbcConnectionHolder connectionHolder) throws SQLException {
    DataSource driverManagerDataSource = new DriverManagerDataSource(
        "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "sa",
        ""
    );

    DataSource pooledDataSource = new PooledDataSource(driverManagerDataSource, 5, 1000);
    return new TransactionContextDataSource(pooledDataSource, connectionHolder);
  }

  @Bean
  public TransactionTemplate transactionTemplate(TransactionManager transactionManager) {
    return new TransactionTemplate(transactionManager);
  }
}
