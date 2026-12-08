package com.diy.framework.datasource;

import java.sql.Connection;
import java.sql.SQLException;

/** 커넥션을 어디서 어떻게 가져오는지 감춘다. */
public interface DataSource {

    Connection getConnection() throws SQLException;
}
