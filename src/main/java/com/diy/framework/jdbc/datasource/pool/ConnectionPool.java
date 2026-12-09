package com.diy.framework.jdbc.datasource.pool;

import java.sql.Connection;
import java.sql.SQLException;

public interface ConnectionPool {
    Connection getConnection() throws RuntimeException, InterruptedException, SQLException;
    void release(Connection connection) throws SQLException, InterruptedException;
    void tearDown() throws SQLException;
}
