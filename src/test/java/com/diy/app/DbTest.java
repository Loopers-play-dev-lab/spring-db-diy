package com.diy.app;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import com.diy.framework.context.ApplicationContext;
import com.diy.framework.jdbc.datasource.DataSource;

import org.junit.jupiter.api.BeforeEach;

abstract class DbTest {

	protected static final DataSource dataSource;

	static {
		final ApplicationContext applicationContext = new ApplicationContext("com.diy.app");
		applicationContext.initialize();
		dataSource = applicationContext.getBean(DataSource.class);
	}

	@BeforeEach
	void setUp() throws SQLException {
		try (Connection con = dataSource.getConnection()) {
			try (Statement stmt = con.createStatement()) {
				stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
			}
		}
	}
}
