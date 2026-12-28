package com.diy.framework.jdbc.datasource;

import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionException;
import com.diy.framework.transaction.TransactionStatus;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;
import java.sql.Connection;
import java.sql.SQLException;

public class DataSourceTransactionManager implements PlatformTransactionManager {
    private final DataSource dataSource;

    public DataSourceTransactionManager(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public TransactionStatus getTransaction() {
        Connection con;
        try {
            con = dataSource.getConnection();
        } catch (SQLException e) {
            throw new TransactionException("Could not open JDBC Connection for transaction", e);
        }
        try {
            con.setAutoCommit(false);
        } catch (SQLException e) {
            DataSourceUtils.releaseConnection(con, dataSource);
            throw new TransactionException("Could not begin JDBC transaction", e);
        }
        TransactionSynchronizationManager.bindResource(dataSource, con);
        return new DataSourceTransactionStatus(con);
    }

    @Override
    public void commit(TransactionStatus status) {
        Connection con = ((DataSourceTransactionStatus) status).connection();
        try {
            con.commit();
        } catch (SQLException e) {
            throw new TransactionException("Could not commit JDBC transaction", e);
        } finally {
            cleanup(con);
        }
    }

    @Override
    public void rollback(TransactionStatus status) {
        Connection con = ((DataSourceTransactionStatus) status).connection();
        try {
            con.rollback();
        } catch (SQLException e) {
            throw new TransactionException("Could not roll back JDBC transaction", e);
        } finally {
            cleanup(con);
        }
    }

    private void cleanup(Connection con) {
        TransactionSynchronizationManager.unbindResource(dataSource);
        try {
            con.setAutoCommit(true);
        } catch (SQLException ignored) {
        }
        DataSourceUtils.releaseConnection(con, dataSource);
    }

    private record DataSourceTransactionStatus(Connection connection) implements TransactionStatus {}
}
