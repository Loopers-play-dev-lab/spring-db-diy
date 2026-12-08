package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.app.datasource.DataSource;
import com.diy.app.datasource.DriverManagerDataSource;
import com.diy.app.datasource.PooledDataSource;
import com.diy.app.datasource.TransactionAwareDataSource;

import java.sql.SQLException;

@Component
public class DbConfig {

    final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    final String username = "sa";
    final String password = "";

    @Bean
    public TransactionAwareDataSource dataSource() throws SQLException {
        final DataSource target = new DriverManagerDataSource(url, username, password);
        return new TransactionAwareDataSource(new PooledDataSource(target, 10, 3000));
    }

}
