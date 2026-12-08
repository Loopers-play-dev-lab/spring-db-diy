package com.diy.framework.transaction;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.ConnectionUtil;
import com.diy.framework.datasource.TransactionAwareDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.concurrent.CompletableFuture;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTemplateTest {

    private final Member member = new Member("1", 10000);

    private TransactionTemplate transactionTemplate;
    private MemberRepository memberRepository;

    @BeforeEach
    void setUp() throws SQLException {
        ConnectionUtil.initSchema();
        TransactionAwareDataSource dataSource = new TransactionAwareDataSource(ConnectionUtil.getDataSource());
        transactionTemplate = new TransactionTemplate(dataSource);
        memberRepository = new MemberRepository(dataSource, transactionTemplate);
    }

    @Test
    void commit() {
        transactionTemplate.execute(() -> memberRepository.save(member));

        assertThat(memberRepository.findById(member.getMemberId())).usingRecursiveComparison().isEqualTo(member);
    }

    @Test
    void rollback() {
        assertThatThrownBy(() -> transactionTemplate.execute(() -> {
            memberRepository.save(member);
            memberRepository.update(member.getMemberId(), 0);
            throw new IllegalStateException("저장 후 실패");
        })).hasMessage("저장 후 실패");

        assertThat(memberRepository.findById(member.getMemberId()).getMemberId()).isNull();
    }

    @Test
    void rollbackDoesNotAffectOtherThread() {
        assertThatThrownBy(() -> transactionTemplate.execute(() -> {
            memberRepository.save(member);
            CompletableFuture.runAsync(() -> memberRepository.save(new Member("2", 20000))).join();
            throw new IllegalStateException("저장 후 실패");
        })).hasMessage("저장 후 실패");

        assertThat(memberRepository.findById(member.getMemberId()).getMemberId()).isNull();
        assertThat(memberRepository.findById("2").getMoney()).isEqualTo(20000);
    }
}
