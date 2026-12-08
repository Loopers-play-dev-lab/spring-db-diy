package com.diy.framework.context;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.transaction.TransactionTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    private final Member member = new Member("1", 10000);

    private Connection connection;
    private MemberRepository memberRepository;

    @BeforeEach
    void setUp() throws SQLException {
        ConnectionUtil.initSchema();
        connection = ConnectionUtil.getConnection();
        memberRepository = new MemberRepository(connection, new TransactionTemplate(connection));
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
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
