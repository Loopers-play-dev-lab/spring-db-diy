package com.diy.framework.jdbc.core;

import java.sql.PreparedStatement;
import java.sql.SQLException;

@FunctionalInterface
public interface PreparedStatementSetter {
    void setParameter(PreparedStatement ps) throws SQLException;
}
