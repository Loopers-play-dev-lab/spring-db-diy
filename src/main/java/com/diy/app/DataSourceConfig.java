package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.ConnectionPool;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;

import static com.diy.app.ConnectionConst.*;

@Component
public class DataSourceConfig {

    private static final int POOL_SIZE = 10;
    private static final long TIMEOUT_MILLIS = 3000;

    @Bean
    public DataSource dataSource() {
        return new ConnectionPool(new DriverManagerDataSource(url, username, password), POOL_SIZE, TIMEOUT_MILLIS);
    }

    @Bean
    public JdbcTemplate jdbcTemplate(final DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate(final JdbcTemplate jdbcTemplate) {
        return new NamedParameterJdbcTemplate(jdbcTemplate);
    }
}
