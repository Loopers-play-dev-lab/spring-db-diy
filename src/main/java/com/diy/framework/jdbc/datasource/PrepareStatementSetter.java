package com.diy.framework.jdbc.datasource;

import java.sql.PreparedStatement;
import java.sql.SQLException;

@FunctionalInterface
public interface PrepareStatementSetter {
    void setParameter(PreparedStatement ps) throws SQLException;
}
