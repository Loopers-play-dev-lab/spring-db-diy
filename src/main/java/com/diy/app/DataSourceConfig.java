package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;
import com.diy.framework.jdbc.SimpleConnectionPool;

import java.sql.SQLException;
import java.time.Duration;

@Component
public class DataSourceConfig {
    private static final int POOL_SIZE = 10;
    private static final Duration TIMEOUT = Duration.ofSeconds(3);

    @Bean
    public DataSource dataSource() throws SQLException {
        final DatabaseProperties properties = DatabaseProperties.load();
        final DataSource delegate = new DriverManagerDataSource(
                properties.url(), properties.username(), properties.password()
        );
        return new SimpleConnectionPool(delegate, POOL_SIZE, TIMEOUT);
    }
}
