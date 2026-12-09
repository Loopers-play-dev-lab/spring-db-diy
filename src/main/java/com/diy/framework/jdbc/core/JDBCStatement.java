package com.diy.framework.jdbc.core;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JDBCStatement implements StatementStrategy {
    private final String sql;
    private final Object[] params;

    public JDBCStatement(String sql, Object... params) {
        this.sql = sql;
        this.params = params;
    }

    @Override
    public PreparedStatement makePreparedStatement(Connection connection) throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql);

        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
        return ps;
    }
}
