package com.diy.framework.jdbc.pool;

import java.sql.Connection;
import java.sql.SQLException;

@FunctionalInterface
interface ConnectionRelease {
    void release(Connection connection) throws SQLException;
}
