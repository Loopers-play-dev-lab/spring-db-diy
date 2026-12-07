package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.jdbc.connection.ConnectionPool;
import com.diy.framework.jdbc.connection.DataSource;
import com.diy.framework.jdbc.connection.DriverManagerDataSource;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.assertj.core.api.Assertions.assertThat;

public class MemberRepositoryTest {
    DataSource dataSource = new DriverManagerDataSource();
    DataSource dataSource2 = new ConnectionPool();




    public MemberRepositoryTest() throws SQLException {
    }

    @Test
    void insertAndFind() throws SQLException {

        MemberRepository memberRepository = new MemberRepository(dataSource);

        Connection connection = null;
        PreparedStatement insertPsmt = null;
        PreparedStatement selectPsmt = null;
        ResultSet rs = null;
        // TODO
        try{
            connection = dataSource.getConnection();

            Member member = new Member("memberA",10000);
            memberRepository.save( member);

            String selectSql = "select money from member where member_id = ?";
            selectPsmt = connection.prepareStatement(selectSql);
            selectPsmt.setString(1,"memberA");
            rs  = selectPsmt.executeQuery();

            assertThat(rs.next()).isTrue();
            int money = rs.getInt("money");
            System.out.println("money = " + money);
            assertThat(money).isEqualTo(10000);

        }finally {
            if(rs!=null){
                try {
                    rs.close();
                }catch (SQLException e) {
                    System.out.println("rs close 실패: " + e.getMessage());
                }
            }
            if(selectPsmt!=null){
                try {
                    selectPsmt.close();
                }catch (SQLException e) {
                    System.out.println("selectPsmt close 실패: " + e.getMessage());
                }
            }
            if(insertPsmt!=null){
                try {
                    insertPsmt.close();
                }catch (SQLException e) {
                    System.out.println("insertPsmt close 실패: " + e.getMessage());
                }

            }
            if(connection!=null){
                try {
                    connection.close();
                }catch (SQLException e) {
                    System.out.println("connection close 실패: " + e.getMessage());
                }

            }
        }

    }

    @Test
    void insertAndFindInConnectionPool() throws SQLException {
        MemberRepository memberRepository = new MemberRepository(dataSource2);
        Connection connection = null;
        PreparedStatement insertPsmt = null;
        PreparedStatement selectPsmt = null;
        ResultSet rs = null;
        // TODO
        try{
            connection = dataSource2.getConnection();

            Member member = new Member("memberA",10000);
            memberRepository.save(member);

            String selectSql = "select money from member where member_id = ?";
            selectPsmt = connection.prepareStatement(selectSql);
            selectPsmt.setString(1,"memberA");
            rs  = selectPsmt.executeQuery();

            assertThat(rs.next()).isTrue();
            int money = rs.getInt("money");
            System.out.println("money = " + money);
            assertThat(money).isEqualTo(10000);

        }finally {
            if(rs!=null){
                try {
                    rs.close();
                }catch (SQLException e) {
                    System.out.println("rs close 실패: " + e.getMessage());
                }
            }
            if(selectPsmt!=null){
                try {
                    selectPsmt.close();
                }catch (SQLException e) {
                    System.out.println("selectPsmt close 실패: " + e.getMessage());
                }
            }
            if(insertPsmt!=null){
                try {
                    insertPsmt.close();
                }catch (SQLException e) {
                    System.out.println("insertPsmt close 실패: " + e.getMessage());
                }

            }
            if(connection!=null){
                try {
                    connection.close();
                }catch (SQLException e) {
                    System.out.println("connection close 실패: " + e.getMessage());
                }

            }
        }

    }
}




