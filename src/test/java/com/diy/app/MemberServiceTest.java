package com.diy.app;

import static org.assertj.core.api.AssertionsForClassTypes.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.diy.framework.jdbc.ConnectionPool;
import com.diy.framework.jdbc.DriverManagerDataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;
import com.diy.framework.transaction.DataSourceTransactionManager;

class MemberServiceTest {
	private static final String URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";
	private static final String INIT_URL = URL + ";INIT=RUNSCRIPT FROM 'classpath:schema.sql'";

	private MemberRepository memberRepository;
	private MemberService memberService;

	@BeforeEach
	void setUp() throws SQLException {
		Connection initConnection = null;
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
		final ConnectionPool connectionPool = new ConnectionPool(new DriverManagerDataSource(URL, USERNAME, PASSWORD), 2, 100);
		memberRepository = new MemberRepository(new NamedParameterJdbcTemplate(new JdbcTemplate(connectionPool)));
		memberService = new MemberService(new DataSourceTransactionManager(connectionPool), memberRepository);
	}

	@Test
	@DisplayName("transfer test")
	void transfer() throws SQLException {
		memberRepository.save(new Member("memberA",10000));
		memberRepository.save(new Member("memberB",10000));

		memberService.transfer("memberA","memberB",2000);

		assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(8000);
		assertThat(memberRepository.findById("memberB").getMoney()).isEqualTo(12000);
	}

	@Test
	@DisplayName("transfer test-> IllegalStateException, rollback")
	void transferEx() throws SQLException {
		memberRepository.save(new Member("memberA",10000));
		memberRepository.save(new Member("ex",10000));

		assertThatThrownBy(()->memberService.transfer("memberA","ex",2000)).isInstanceOf(IllegalStateException.class);

		assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(10000);
		assertThat(memberRepository.findById("ex").getMoney()).isEqualTo(10000);
	}
}
