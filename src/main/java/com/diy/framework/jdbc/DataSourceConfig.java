package com.diy.framework.jdbc;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

import java.sql.SQLException;

import static com.diy.framework.jdbc.ConnectionConst.*;

@Component
public class DataSourceConfig {

    @Bean
    public DataSource dataSource() throws SQLException {
        return new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, POOL_SIZE);
    }
}
