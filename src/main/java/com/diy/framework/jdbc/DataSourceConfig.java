package com.diy.framework.jdbc;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

import static com.diy.framework.jdbc.ConnectionConst.*;

@Component
public class DataSourceConfig {

    @Bean
    public DataSource dataSource() {
        return new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);
    }
}
