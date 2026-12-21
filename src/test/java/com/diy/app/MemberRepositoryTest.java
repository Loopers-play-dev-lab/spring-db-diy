package com.diy.app;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.diy.framework.jdbc.ConnectionPool;
import com.diy.framework.jdbc.DriverManagerDataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;

class MemberRepositoryTest {
	private static final String URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";
	private static final String INIT_URL = URL + ";INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
	private Connection connection;

	private MemberRepository memberRepository;

	@BeforeEach
	void setUp() throws SQLException {
		Connection initConnection = null;
		memberRepository = new MemberRepository(new NamedParameterJdbcTemplate(new JdbcTemplate(new ConnectionPool(new DriverManagerDataSource(URL,USERNAME,PASSWORD),2,100))));
		try{
			initConnection = DriverManager.getConnection(INIT_URL, USERNAME, PASSWORD);
		}finally{
			if(initConnection != null){
				try{
					initConnection.close();
				}catch(SQLException e){
					e.printStackTrace();
				}
			}
		}
		connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
	}

	@AfterEach
	void tearDown(){
		if(connection != null){
			try{
				connection.close();
			}catch(SQLException e){
				e.printStackTrace();
			}
		}
	}


	@Test
	@DisplayName("save-find test")
	void save() throws SQLException {
		memberRepository.save(new Member("memberA",10000));
		Member foundMember = memberRepository.findById("memberA");
		assertThat(foundMember).isNotNull();
		assertThat(foundMember.getMemberId()).isEqualTo("memberA");
		assertThat(foundMember.getMoney()).isEqualTo(10000);

		Member notFoundMember = memberRepository.findById("memberB");
		assertThat(notFoundMember).isNull();
	}

	@Test
	@DisplayName("update test")
	void update() throws SQLException {
		memberRepository.save(new Member("memberA",10000));
		memberRepository.update("memberA",20000);
		Member foundMember = memberRepository.findById("memberA");
		assertThat(foundMember).isNotNull();
		assertThat(foundMember.getMemberId()).isEqualTo("memberA");
		assertThat(foundMember.getMoney()).isEqualTo(20000);
	}

	@Test
	@DisplayName("delete test")
	void delete() throws SQLException {
		memberRepository.save(new Member("memberA",10000));
		memberRepository.delete("memberA");
		Member foundMember = memberRepository.findById("memberA");
		assertThat(foundMember).isNull();
	}

	@Test
	@DisplayName("findById test")
	void findById() throws SQLException {
		memberRepository.save(new Member("member'A",10000));
		Member foundMember = memberRepository.findById("member'A");
		assertThat(foundMember).isNotNull();
		assertThat(foundMember.getMemberId()).isEqualTo("member'A");
	}

	@Test
	@DisplayName("stateFindById test-> SQLException")
	void stateFindById() throws SQLException {
		memberRepository.save(new Member("member'A",10000));
		assertThatThrownBy(()->memberRepository.stateFindById("member'A")).isInstanceOf(SQLException.class);
	}
}