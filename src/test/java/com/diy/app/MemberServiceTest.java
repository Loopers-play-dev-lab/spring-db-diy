package com.diy.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.spy;

import com.diy.framework.context.ApplicationContext;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.transaction.PlatformTransactionManager;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MemberServiceTest {
    MemberService memberService;
    MemberRepository memberRepository;
    PlatformTransactionManager transactionManager;

    @BeforeEach
    void setUp() throws SQLException {
        ApplicationContext context = new ApplicationContext("com.diy.app");
        context.initialize();

        memberService = context.getBean(MemberService.class);
        memberRepository = context.getBean(MemberRepository.class);
        transactionManager = context.getBean(PlatformTransactionManager.class);

        DataSource dataSource = context.getBean(DataSource.class);
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {
            statement.execute("runscript from 'classpath:/schema.sql'");
        }
    }

    @Test
    void transfer() {
        memberRepository.save(new Member("memberA", 1000));
        memberRepository.save(new Member("memberB", 2000));

        memberService.transfer("memberA", "memberB", 500);

        assertThat(memberRepository.findById("memberA"))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(500));
        assertThat(memberRepository.findById("memberB"))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(2500));
    }

    @Test
    void transferRollsBack() {
        memberRepository.save(new Member("memberA", 1000));
        memberRepository.save(new Member("ex", 2000));

        MemberRepository failingMemberRepository = spy(memberRepository);
        doThrow(IllegalStateException.class)
                .when(failingMemberRepository)
                .update(argThat(m -> m.getMemberId().equals("ex")));
        memberService = new MemberService(transactionManager, failingMemberRepository);

        assertThatExceptionOfType(IllegalStateException.class)
                .isThrownBy(() -> memberService.transfer("memberA", "ex", 500));

        assertThat(memberRepository.findById("memberA"))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(1000));
        assertThat(memberRepository.findById("ex"))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(2000));
    }
}
