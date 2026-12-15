package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;

import java.sql.SQLException;

@Component
public class DataSourceConfig {

    public DataSource dataSource() {
        final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
        final String username = "sa";
        final String password = "";

        return new DriverManagerDataSource(url, username, password);
    }

    @Bean
    public DataSource connectionPoolDataSource() throws SQLException {
        return new ConnectionPoolDataSource(dataSource());
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate(DataSource dataSource) {
        return new NamedParameterJdbcTemplate(dataSource);
    }
}
