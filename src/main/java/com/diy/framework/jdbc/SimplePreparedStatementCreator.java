package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

class SimplePreparedStatementCreator implements PreparedStatementCreator {

    private final String sql;

    SimplePreparedStatementCreator(final String sql) {
        this.sql = sql;
    }

    @Override
    public PreparedStatement createPreparedStatement(final Connection con) throws SQLException {
        return con.prepareStatement(sql);
    }
}
