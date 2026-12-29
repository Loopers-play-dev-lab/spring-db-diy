package com.diy.framework.jdbc;

import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public final class TestSchema {

    private TestSchema() {}

    public static void reset(DataSource dataSource) throws SQLException {
        try (Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement()) {
            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }
}
