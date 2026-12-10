package com.diy.app;

import java.sql.Connection;
import java.sql.SQLException;

import com.diy.framework.context.ApplicationContext;
import com.diy.framework.jdbc.datasource.DataSource;

/**
 * 웹 서버 없이 컨테이너만 띄우는 실행 진입점.
 * 주차가 진행되면서 여기서 확인할 내용이 늘어난다.
 */
public class DiyDbApplication {

	public static void main(final String[] args) throws SQLException {
		final ApplicationContext applicationContext = new ApplicationContext("com.diy");
		applicationContext.initialize();

		System.out.println("컨테이너 초기화 완료");

		final DataSource dataSource = applicationContext.getBean(DataSource.class);

		try (Connection con = dataSource.getConnection()) {
			System.out.println("DataSource가 돌려준 Connection 클래스 : " + con.getClass());
		}
	}
}
