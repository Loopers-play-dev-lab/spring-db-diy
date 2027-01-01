package com.diy.app.service;

import com.diy.app.domain.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.ApplicationContext;
import com.diy.framework.jdbc.TestSchema;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.tx.support.TransactionSynchronizationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private DataSource dataSource;
    private MemberRepository memberRepository;
    private MemberService memberService;

    @BeforeEach
    void setUp() throws SQLException {
        ApplicationContext context = new ApplicationContext("com.diy.app");
        context.initialize();

        dataSource = context.getBean(DataSource.class);
        memberRepository = context.getBean(MemberRepository.class);
        memberService = context.getBean(MemberService.class);

        TestSchema.reset(dataSource);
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

    @Test
    @DisplayName("@Transactional이 있는 빈은 프록시로 등록된다.")
    void registeredAsProxy() {
        assertThat(memberService.getClass()).isNotEqualTo(MemberService.class);
        assertThat(memberService.getClass().getSuperclass()).isEqualTo(MemberService.class);
    }

    @Test
    @DisplayName("가입하면 축하 포인트 100점이 지급된다.")
    void join() {
        memberService.join("memberA", "recommender");

        assertThat(memberRepository.findByMemberId("memberA").getMoney()).isEqualTo(100);
    }

    @Test
    @DisplayName("추천인을 입력하면 추천인에게도 100점이 지급된다.")
    void joinWithRecommender() {
        memberRepository.save(new Member("recommender", 0));

        memberService.join("memberA", "recommender");

        assertThat(memberRepository.findByMemberId("memberA").getMoney()).isEqualTo(100);
        assertThat(memberRepository.findByMemberId("recommender").getMoney()).isEqualTo(100);
    }

    @Test
    @DisplayName("추천인 포인트 지급이 실패해도 가입은 성공한다.")
    void joinWithRecommenderFails() {
        memberService.join("memberA", "noRecommender");

        assertThat(memberRepository.findByMemberId("memberA").getMoney()).isEqualTo(100);
    }
}