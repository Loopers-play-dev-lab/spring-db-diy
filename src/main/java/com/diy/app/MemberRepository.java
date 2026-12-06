package com.diy.app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;

@Component
public class MemberRepository {

	private final DataSource dataSource;

	public MemberRepository(DataSource dataSource) {
		this.dataSource = dataSource;
	}

	public void save(final Member member) throws SQLException{
		final String sql = "insert into member(member_id, money) values(?,?)";
		Connection con = null;
		PreparedStatement preparedStatement = null;
		try{
			con = dataSource.getConnection();
			preparedStatement = con.prepareStatement(sql);
			preparedStatement.setString(1, member.getMemberId());
			preparedStatement.setInt(2,member.getMoney());
			preparedStatement.executeUpdate();
		}finally{
			if(preparedStatement != null){
				try{
					preparedStatement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(con != null){
				try{
					con.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
		}

	}

	public Member stateFindById(final String memberId) throws SQLException{
		final String sql = "select member_id, money from member where member_id = '" + memberId + "'";
		Member member = null;
		Connection con = null;
		Statement statement = null;
		ResultSet resultSet = null;
		try{
			con = dataSource.getConnection();
			statement = con.createStatement();
			resultSet = statement.executeQuery(sql);
			if(resultSet.next()){
				member = new Member(resultSet.getString("member_id"),resultSet.getInt("money"));
			}
			return member;
		}finally{
			if(resultSet != null){
				try{
					resultSet.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(statement != null){
				try{
					statement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(con != null){
				try{
					con.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
		}

	}

	public Member findById(final String memberId) throws SQLException {
		final String sql = "select member_id, money from member where member_id = ?";
		Connection con = null;
		PreparedStatement preparedStatement = null;
		ResultSet resultSet = null;
		try{
			con = dataSource.getConnection();
			preparedStatement = con.prepareStatement(sql);
			preparedStatement.setString(1, memberId);
			resultSet = preparedStatement.executeQuery();
			if(resultSet.next()){
				return new Member(resultSet.getString("member_id"),resultSet.getInt("money"));
			}
		}finally{
			// resultSet -> preparedStatement순으로 닫기
			if(resultSet!=null){
				try{
					resultSet.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(preparedStatement != null){
				try{
					preparedStatement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(con != null){
				try{
					con.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
		}
		return null;
	}

	public void update( final String memberId, final int money) throws SQLException {
		final String sql = "update member set money = ? where member_id = ?";
		Connection con = null;
		PreparedStatement preparedStatement = null;
		try{
			con = dataSource.getConnection();
			preparedStatement = con.prepareStatement(sql);
			preparedStatement.setInt(1, money);
			preparedStatement.setString(2, memberId);
			preparedStatement.executeUpdate();
		}finally{
			if(preparedStatement != null){
				try{
					preparedStatement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(con != null){
				try{
					con.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
		}
	}

	public void delete( final String memberId) throws SQLException {
		final String sql = "delete from member where member_id = ?";
		Connection con = null;
		PreparedStatement preparedStatement = null;
		try{
			con = dataSource.getConnection();
			preparedStatement = con.prepareStatement(sql);
			preparedStatement.setString(1, memberId);
			preparedStatement.executeUpdate();
		}finally {
			if(preparedStatement != null){
				try{
					preparedStatement.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
			if(con != null){
				try{
					con.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
		}
	}
}
