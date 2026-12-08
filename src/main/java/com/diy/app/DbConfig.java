package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.datasource.DriverManagerDataSource;
import com.diy.framework.datasource.TransactionAwareDataSource;

@Component
public class DbConfig {

    final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    final String username = "sa";
    final String password = "";

    @Bean
    public TransactionAwareDataSource dataSource() {
        return new TransactionAwareDataSource(new DriverManagerDataSource(url, username, password));
    }

}
