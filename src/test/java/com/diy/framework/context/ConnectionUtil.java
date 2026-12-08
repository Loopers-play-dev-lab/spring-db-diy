package com.diy.framework.context;

import com.diy.framework.datasource.DataSource;
import com.diy.framework.datasource.DriverManagerDataSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConnectionUtil {
    private static final String H2_URL = "jdbc:h2:~/test";
    private static final String H2_USER = "sa";
    private static final String H2_PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(H2_URL, H2_USER, H2_PASSWORD);
    }

    public static DataSource getDataSource() {
        return new DriverManagerDataSource(H2_URL, H2_USER, H2_PASSWORD);
    }

    public static void initSchema() throws SQLException {
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }
}
