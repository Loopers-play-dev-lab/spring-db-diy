package com.diy.app.service;

import com.diy.app.domain.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceTransactionManager;
import com.diy.framework.tx.TransactionSynchronizationManager;
import com.diy.framework.tx.TransactionTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static com.diy.framework.jdbc.TestDbConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private DataSource dataSource;
    private MemberRepository memberRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, 1);
        memberRepository = new MemberRepository(new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource)));
        memberService = new MemberService(new TransactionTemplate(new DataSourceTransactionManager(dataSource)), memberRepository);

        try (Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement()) {
            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    @Test
    @DisplayName("정상적으로 이체 진행된다.")
    void transfer() {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("memberB", 10000));

        memberService.transfer("memberA", "memberB", 5000);

        assertThat(memberRepository.findByMemberId("memberA").getMoney()).isEqualTo(5000);
        assertThat(memberRepository.findByMemberId("memberB").getMoney()).isEqualTo(15000);

        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
    }

    @Test
    @DisplayName("이체 중 예외가 발생하면 롤백된다.")
    void rollbackWhenTransferException() {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("ex", 10000));

        assertThatThrownBy(() -> memberService.transfer("memberA", "ex", 5000))
                .isInstanceOf(IllegalStateException.class);

        assertThat(memberRepository.findByMemberId("memberA").getMoney()).isEqualTo(10000);
        assertThat(memberRepository.findByMemberId("ex").getMoney()).isEqualTo(10000);

        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
    }
}