package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

public interface DataSource {
  Connection getConnection() throws SQLException;

  default void discardConnection(Connection connection) throws SQLException {
    connection.close();
  }
}
