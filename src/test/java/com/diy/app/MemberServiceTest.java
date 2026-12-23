package com.diy.app;

import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.jdbc.template.JdbcTemplate;
import com.diy.framework.jdbc.template.NamedJdbcTemplate;
import com.diy.framework.jdbc.transaction.JdbcTransactionManager;
import com.diy.framework.jdbc.transaction.TransactionTemplate;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static com.diy.common.ConnectionConst.*;

public class MemberServiceTest {
    private final DataSource dataSource = new DriverManagerDataSource(JDBC_URL, JDBC_USER_NAME, JDBC_PASSWORD);
    private final DataSource connectionPool = new ConnectionPool(dataSource, 10, 30000);
    private final JdbcTemplate jdbcTemplate = new JdbcTemplate(connectionPool);
    private final NamedJdbcTemplate namedJdbcTemplate = new NamedJdbcTemplate(jdbcTemplate);
    private final MemberRepository memberRepository = new MemberRepository(namedJdbcTemplate);
    MemberService memberService = new MemberService(memberRepository, new TransactionTemplate(new JdbcTransactionManager(connectionPool)));

    @BeforeEach
    @DisplayName("테이블 초기화")
    public void beforeEach() throws SQLException {
        String runScript = "RUNSCRIPT FROM 'classpath:schema.sql'";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(runScript);
        ) {
            preparedStatement.execute();
        }

        memberRepository.save(new Member("member1", 10000));
        memberRepository.save(new Member("member2", 10000));
        memberRepository.save(new Member("ex", 10000));
    }

    @Test
    @DisplayName("회원간 돈 이동 에러 롤백 테스트")
    void transferException() throws SQLException, IllegalStateException {
        Assertions.assertThrows(IllegalStateException.class, () -> memberService.transfer("member1", "ex", 1000));
        Assertions.assertEquals(10000, memberRepository.findById("member1").getMoney());
        Assertions.assertEquals(10000, memberRepository.findById("ex").getMoney());
    }

    @Test
    @DisplayName("회원간 돈 이동 테스트")
    void transfer() throws SQLException {
        memberService.transfer("member1", "member2", 1000);
        Assertions.assertEquals(9000, memberRepository.findById("member1").getMoney());
        Assertions.assertEquals(11000, memberRepository.findById("member2").getMoney());
    }

}
