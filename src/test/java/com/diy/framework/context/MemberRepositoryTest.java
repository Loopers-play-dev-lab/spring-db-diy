package com.diy.framework.context;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.datasource.TransactionAwareDataSource;
import com.diy.framework.transaction.TransactionTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    private final Member member = new Member("1", 10000);

    private MemberRepository memberRepository;

    @BeforeEach
    void setUp() throws SQLException {
        ConnectionUtil.initSchema();
        TransactionAwareDataSource dataSource = new TransactionAwareDataSource(ConnectionUtil.getDataSource());
        memberRepository = new MemberRepository(dataSource, new TransactionTemplate(dataSource));
    }

    @Test
    void save() {
        memberRepository.save(member);

        Member found = memberRepository.findById(member.getMemberId());

        assertThat(found).usingRecursiveComparison().isEqualTo(member);
    }

    @Test
    void findById() {
        Member otherMember = new Member("2", 20000);
        memberRepository.save(otherMember);
        memberRepository.save(member);

        Member found = memberRepository.findById(member.getMemberId());

        assertThat(found).usingRecursiveComparison().isEqualTo(member);
    }

    @Test
    void update() {
        memberRepository.save(member);
        int updatedMoney = member.getMoney() + 10000;

        memberRepository.update(member.getMemberId(), updatedMoney);

        assertThat(memberRepository.findById(member.getMemberId()).getMoney()).isEqualTo(updatedMoney);
    }

    @Test
    void delete() {
        memberRepository.save(member);

        memberRepository.delete(member.getMemberId());

        assertThat(memberRepository.findById(member.getMemberId()).getMemberId()).isNull();
    }
}
