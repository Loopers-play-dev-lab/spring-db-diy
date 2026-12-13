package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.BasicConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;

import java.sql.SQLException;

@Component
public class DataSourceConfig {
    @Bean
    public DataSource connectionPooledDataSource() throws SQLException {
        final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
        final String username = "sa";
        final String password = "";

        return new BasicConnectionPool(new DriverManagerDataSource(url, username, password));
    }
}
