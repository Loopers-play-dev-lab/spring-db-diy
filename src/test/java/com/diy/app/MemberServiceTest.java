package com.diy.app;


import com.diy.framework.data.DataSource;
import com.diy.framework.data.transaction.DataSourceTransactionManager;
import com.diy.framework.data.transaction.PlatformTransactionManager;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.NamedParameterJdbcTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;

class MemberServiceTest {

    private static final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String username = "sa";
    private static final String password = "";

    MemberService memberService;
    MemberRepository memberRepository;

    @BeforeEach
    void setUp() throws SQLException {
        try (final Connection connection = DriverManager.getConnection(url, username, password);
             final Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS member");
            stmt.execute("""
            CREATE TABLE member (
                member_id varchar(100) PRIMARY KEY,
                money VARCHAR(100)
            )
        """);
        }

        final DataSourceConfig dataSourceConfig = new DataSourceConfig();
        final DataSource dataSource = dataSourceConfig.connectionPoolDataSource();

        memberRepository = new MemberRepository(new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource)));

        final PlatformTransactionManager transactionManager = new DataSourceTransactionManager(dataSource);
        memberService = new MemberService(memberRepository, transactionManager);
    }

    @Test
    @DisplayName("예외가 발생하면 롤백이 되어야 한다.")
    void transfer() throws SQLException {
        // given
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("ex", 10000));

        // when
        assertThatThrownBy(() ->
                memberService.transfer("memberA", "ex", 2000))
                .isInstanceOf(IllegalStateException.class);

        // then
        Member memberA = memberRepository.findById("memberA");
        Member memberEx = memberRepository.findById("ex");
        assertThat(memberA.getMoney()).isEqualTo(10000);
        assertThat(memberEx.getMoney()).isEqualTo(10000);
    }
}