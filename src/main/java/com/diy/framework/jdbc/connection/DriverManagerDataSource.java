package com.diy.framework.jdbc.connection;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.PriorityQueue;
import java.util.Queue;

public class DriverManagerDataSource implements DataSource{



    @Override
    public Connection getConnection() throws SQLException {
        final String url = ConnectionConst.H2_URL;
        final String username = ConnectionConst.H2_USERNAME;
        final String password = ConnectionConst.H2_PASSWORD;
        return DriverManager.getConnection(url,username,password);
    }


}
