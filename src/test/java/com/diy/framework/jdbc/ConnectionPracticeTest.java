package com.diy.framework.jdbc;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class ConnectionPracticeTest {
	private static final String URL = "jdbc:mysql://localhost:3307/diy";
	private static final String USERNAME = "root";
	private static final String PASSWORD = "root";

	@BeforeEach
	void clearMember() throws SQLException {
		Connection connection = null;
		PreparedStatement preparedStatement = null;
		try{
			connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
			preparedStatement = connection.prepareStatement("delete from member");
			preparedStatement.executeUpdate();
		} finally {
			if(preparedStatement != null){
				try {
					preparedStatement.close();
				}catch (SQLException e){
					e.printStackTrace();
				}
			}

			if(connection != null){
				try {
					connection.close();
				}catch (SQLException e){
					e.printStackTrace();
				}
			}
		}

	}

	@Test
	void insertAndFind()throws SQLException{
		Connection connection = null;
		PreparedStatement insertStatement = null;
		PreparedStatement selectStatement = null;
		ResultSet resultSet = null;

		try{
			connection = DriverManager.getConnection(URL,USERNAME,PASSWORD);

			//저장
			insertStatement = connection.prepareStatement("insert into member(member_id, money) values (?, ?)");
			insertStatement.setString(1, "memberA");
			insertStatement.setInt(2, 10000);
			int updated = insertStatement.executeUpdate();
			System.out.println("updated = "+updated);

			//조회
			selectStatement = connection.prepareStatement("select money from member where member_id = ?");
			selectStatement.setString(1,"memberA");
			resultSet = selectStatement.executeQuery();


			assertThat(resultSet.next()).isTrue();
			int money = resultSet.getInt("money");
			System.out.println("money = "+money);
			assertThat(money).isEqualTo(10000);
		}finally{
			if(resultSet!=null){
				try{
					resultSet.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(selectStatement!=null){
				try{
					selectStatement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(insertStatement!=null){
				try{
					insertStatement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(connection!=null){
				try{
					connection.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
		}
	}
}
