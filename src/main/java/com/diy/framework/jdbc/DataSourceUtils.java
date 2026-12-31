package com.diy.framework.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

public class DataSourceUtils {
	private DataSourceUtils(){}

	public static Connection getConnection(DataSource ds) throws SQLException {
		Connection conn =TransactionSynchronizationManager.getResource(ds);
		if(conn == null){
			return ds.getConnection();
		}
		return conn;
	}

	public static void releaseConnection(Connection con, DataSource ds) throws SQLException{
		if(con == null) return;
		Connection bound = TransactionSynchronizationManager.getResource(ds);
		if(bound == con) return;
		con.close();
	}
}
