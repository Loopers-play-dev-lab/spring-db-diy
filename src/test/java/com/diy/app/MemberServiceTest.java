package com.diy.app;

import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.ApplicationContext;
import com.diy.framework.jdbc.DataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private MemberRepository memberRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() throws Exception {
        ApplicationContext context = new ApplicationContext("com.diy.app", "com.diy.framework.jdbc");
        context.initialize();
        memberRepository = context.getBean(MemberRepository.class);
        memberService = context.getBean(MemberService.class);
        DataSource dataSource = context.getBean(DataSource.class);

        try (Connection connection = dataSource.getConnection(); Statement statement = connection.createStatement()) {
            statement.execute("drop table if exists member");
            statement.execute("create table member (member_id varchar(20) primary key, money int not null)");
        }
    }

    @Test
    void transferCommitsBothBalanceChanges() throws Exception {
        memberRepository.save(new Member("from", 10000));
        memberRepository.save(new Member("to", 5000));

        memberService.transfer("from", "to", 3000);

        assertThat(memberRepository.findById("from").getMoney()).isEqualTo(7000);
        assertThat(memberRepository.findById("to").getMoney()).isEqualTo(8000);
    }

    @Test
    void transferRollsBackWhenExceptionOccursForExMember() throws Exception {
        memberRepository.save(new Member("from", 10000));
        memberRepository.save(new Member("ex", 5000));

        assertThatThrownBy(() -> memberService.transfer("from", "ex", 3000))
                .isInstanceOf(IllegalStateException.class);

        assertThat(memberRepository.findById("from").getMoney()).isEqualTo(10000);
        assertThat(memberRepository.findById("ex").getMoney()).isEqualTo(5000);
    }
}
