package com.diy.framework.transaction;

import java.sql.SQLException;

public interface TransactionManager {

    TransactionStatus getTransaction() throws SQLException;

    void commit(TransactionStatus status) throws SQLException;

    void rollback(TransactionStatus status) throws SQLException;
}
