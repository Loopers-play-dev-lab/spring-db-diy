package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.jdbc.template.JdbcTemplate;
import com.diy.framework.jdbc.template.NamedJdbcTemplate;
import com.diy.framework.jdbc.transaction.JdbcTransactionManager;
import com.diy.framework.jdbc.transaction.TransactionTemplate;

import java.sql.SQLException;

import static com.diy.common.ConnectionConst.*;

@Component
public class DataSourceConfig {

    @Bean
    public DataSource dataSource() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(JDBC_URL, JDBC_USER_NAME, JDBC_PASSWORD);
        return new ConnectionPool(dataSource, 5, 30000);
    }

    @Bean
    public JdbcTemplate jdbcTemplate(final DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public NamedJdbcTemplate namedJdbcTemplate(final DataSource dataSource) {
        return new NamedJdbcTemplate(jdbcTemplate(dataSource));
    }

    @Bean
    public JdbcTransactionManager jdbcTransactionManager(final DataSource dataSource) {
        return new JdbcTransactionManager(dataSource);
    }

    @Bean
    public TransactionTemplate transactionTemplate(final JdbcTransactionManager jdbcTransactionManager) {
        return new TransactionTemplate(jdbcTransactionManager);
    }
}
