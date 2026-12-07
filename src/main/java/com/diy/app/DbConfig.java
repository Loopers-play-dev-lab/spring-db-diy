package com.diy.app;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Component
public class DbConfig {

    final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    final String username = "sa";
    final String password = "";

    @Bean
    public Connection connection() {
        try {
            return DriverManager.getConnection(url, username, password);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }

}
