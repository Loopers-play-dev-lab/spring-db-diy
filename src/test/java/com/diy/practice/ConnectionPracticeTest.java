package com.diy.practice;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public class ConnectionPracticeTest {

	private static class ConnectionConst {
		private static final String H2_URL = "jdbc:h2:mem:practice;DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
		private static final String H2_USERNAME = "sa";
		private static final String H2_PASSWORD = "";
	}

	private final String insertSql = "INSERT INTO member(member_id, money) values (?, ?)";
	private final String memberId = "memberA";
	private final String selectSql = "SELECT money FROM member WHERE member_id = ?";
	private final int money = 10000;

	@Test
	@DisplayName("try - finally로만 처리")
	void insertAndFind() throws SQLException {
		Connection connection = null;
		PreparedStatement insertPstmt = null;
		PreparedStatement selectPstmt = null;
		ResultSet resultSet = null;

		try {
			connection = DriverManager.getConnection(
				ConnectionConst.H2_URL,
				ConnectionConst.H2_USERNAME,
				ConnectionConst.H2_PASSWORD
			);

			insertPstmt = connection.prepareStatement(insertSql);
			insertPstmt.setString(1, memberId);
			insertPstmt.setInt(2, money);
			int count = insertPstmt.executeUpdate();
			System.out.println("DB에 저장된 데이터 갯수 : " + count);

			selectPstmt = connection.prepareStatement(selectSql);
			selectPstmt.setString(1, memberId);
			resultSet = selectPstmt.executeQuery();

			if (resultSet.next()) {
				System.out.println("금액 조회 결과 : " + resultSet.getInt("money"));
			}
		} finally {
			try {
				if (resultSet != null) {
					resultSet.close();
				}
			} finally {
				try {
					if (selectPstmt != null) {
						selectPstmt.close();
					}
				} finally {
					try {
						if (insertPstmt != null) {
							insertPstmt.close();
						}
					} finally {
						if (connection != null) {
							connection.close();
						}
					}
				}
			}
		}
	}

	@Test
	@DisplayName("try with resources로 처리")
	void insertAndFind_tryWithResources() throws SQLException {
		try (Connection connection = DriverManager.getConnection(
			ConnectionConst.H2_URL,
			ConnectionConst.H2_USERNAME,
			ConnectionConst.H2_PASSWORD
		)) {
			try (PreparedStatement insertPstmt = connection.prepareStatement(insertSql)) {
				insertPstmt.setString(1, memberId);
				insertPstmt.setInt(2, money);
				int count = insertPstmt.executeUpdate();
				System.out.println("DB에 저장된 데이터 갯수 : " + count);
			}

			try (PreparedStatement selectPstmt = connection.prepareStatement(selectSql)) {
				selectPstmt.setString(1, memberId);
				try (ResultSet resultSet = selectPstmt.executeQuery()) {
					if (resultSet.next()) {
						System.out.println("금액 조회 결과 : " + resultSet.getInt("money"));
					}
				}
			}
		}
	}

}
