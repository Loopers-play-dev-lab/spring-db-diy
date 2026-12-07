package com.diy.config;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;

import java.sql.SQLException;

@Component
public class DataSourceConfig {

    @Bean
    public DataSource dataSource() throws SQLException {
        DataSource driverManagerDataSource = new DriverManagerDataSource(
                ConnectionConst.H2_URL, ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD
        );
        return new ConnectionPool(driverManagerDataSource, 10, 5);
    }

}
