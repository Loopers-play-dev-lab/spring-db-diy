package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceProperties;
import com.diy.framework.jdbc.datasource.DataSourceTransactionManager;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.jdbc.pool.PooledDataSource;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.support.TransactionTemplate;
import java.sql.SQLException;
import java.time.Duration;

@Component
public class DiyDbConfig {
    @Bean
    public DataSourceProperties dataSourceProperties() {
        return DataSourceProperties.load("application.properties");
    }

    @Bean
    public DataSource dataSource(DataSourceProperties props) throws SQLException {
        DriverManagerDataSource connectionFactory =
                new DriverManagerDataSource(props.url(), props.username(), props.password());
        return new PooledDataSource(connectionFactory, 10, Duration.ofSeconds(30));
    }

    @Bean
    public PlatformTransactionManager transactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }

    @Bean
    public JdbcTemplate jdbcTemplate(DataSource dataSource) {
        return new JdbcTemplate(dataSource);
    }

    @Bean
    public NamedParameterJdbcTemplate namedParameterJdbcTemplate(JdbcTemplate jdbcTemplate) {
        return new NamedParameterJdbcTemplate(jdbcTemplate);
    }

    @Bean
    public TransactionTemplate transactionTemplate(PlatformTransactionManager transactionManager) {
        return new TransactionTemplate(transactionManager);
    }

    @Bean
    public MemberRepository memberRepository(JdbcTemplate jdbcTemplate) {
        return new JdbcMemberRepository(jdbcTemplate);
    }
}
