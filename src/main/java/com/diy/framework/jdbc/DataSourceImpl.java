package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataSourceImpl implements DataSource {

    @Override
    public Connection getConnection() throws SQLException {
        final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
        final String username = "sa";
        final String password = "";

        Connection connection = DriverManager.getConnection(url, username, password);
        return connection;
    }
}
