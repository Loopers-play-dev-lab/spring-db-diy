package com.diy.framework.jdbc.transaction;

import java.sql.SQLException;

@FunctionalInterface
public interface TransactionExecute<T> {
    T apply() throws SQLException;
}
