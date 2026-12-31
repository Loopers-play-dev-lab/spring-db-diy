package com.diy.framework.jdbc.transaction;

import java.sql.SQLException;

@FunctionalInterface
public interface TransactionExecuteWithoutResult {
    void apply() throws SQLException;
}
