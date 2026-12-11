package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.DataSource;

import java.sql.SQLException;

@Component
public class DataSourceConfig {

//    @Bean
    public DataSource dataSource() {
        final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
        final String username = "sa";
        final String password = "";

        return new DriverManagerDataSource(url, username, password);
    }

    @Bean
    public DataSource connectionPoolDataSource() throws SQLException {
        final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
        final String username = "sa";
        final String password = "";

        return new ConnectionPoolDataSource(new DriverManagerDataSource(url, username, password));
    }
}
