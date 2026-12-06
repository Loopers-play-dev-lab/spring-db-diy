package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DataSourceProperties;
import com.diy.framework.jdbc.DriverManagerDataSource;

@Component
public class DiyDbConfig {
    @Bean
    public DataSourceProperties dataSourceProperties() {
        return DataSourceProperties.load("application.properties");
    }

    @Bean
    public DataSource dataSource(DataSourceProperties props) {
        return new DriverManagerDataSource(props.url(), props.username(), props.password());
    }
}
