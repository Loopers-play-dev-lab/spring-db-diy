package com.diy.app;

import com.diy.config.ConnectionConst;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.transaction.DataSourceTransactionManager;
import com.diy.framework.transaction.TransactionTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private ConnectionPool connectionPool;
    private MemberRepository memberRepository;
    private TransactionTemplate transactionTemplate;
    private MemberService memberService;

    @BeforeEach
    void setUp() throws SQLException {
        // 트랜잭션 도중 다른 커넥션을 빌리려 하면 대여시간 초과로 오류
        connectionPool = new ConnectionPool(new DriverManagerDataSource(ConnectionConst.H2_URL, ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD), 1, 1);
        JdbcTemplate jdbcTemplate = new JdbcTemplate(connectionPool);
        jdbcTemplate.update("create table member (member_id varchar(20) not null, money int not null default 0, primary key (member_id))");

        memberRepository = new MemberRepository(jdbcTemplate);
        transactionTemplate = new TransactionTemplate(new DataSourceTransactionManager(connectionPool));
        memberService = new MemberService(memberRepository, transactionTemplate);

        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("memberB", 10000));
        memberRepository.save(new Member("ex", 10000));
    }

    @AfterEach
    void tearDown() {
        if (connectionPool != null) {
            connectionPool.shutdown();
        }
    }

    @Test
    void 정상_이체시_A는_2000원_줄고_B는_2000원_증가한다() {
        memberService.transfer("memberA", "memberB", 2000);

        assertThat(memberRepository.findById("memberA").orElseThrow().getMoney()).isEqualTo(8000);
        assertThat(memberRepository.findById("memberB").orElseThrow().getMoney()).isEqualTo(12000);
    }

    @Test
    void 이체_도중_예외발생_시_A에서_뺀_돈도_롤백된다() {
        assertThatThrownBy(() -> memberService.transfer("memberA", "ex", 2000)).isInstanceOf(IllegalStateException.class);

        assertThat(memberRepository.findById("memberA").orElseThrow().getMoney()).isEqualTo(10000);
        assertThat(memberRepository.findById("ex").orElseThrow().getMoney()).isEqualTo(10000);
    }

    @Test
    void 이체가_끝나면_커넥션이_자동_커밋으로_풀에_돌아간다() throws SQLException {
        assertThatThrownBy(() -> memberService.transfer("memberA", "ex", 2000));

        try (Connection connection = connectionPool.getConnection()) {
            assertThat(connection.getAutoCommit()).isTrue();
        }
    }

    @Test
    void 트랜잭션_도중에는_조회를_해도_커넥션이_풀에_돌아가지_않는다() {
        transactionTemplate.executeWithoutResult(() -> {
            memberRepository.findById("memberA");

            assertThatThrownBy(() -> connectionPool.getConnection()).hasMessage("커넥션 대여시간 초과");
        });
    }
}
