package com.diy.framework.transaction;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.ConnectionUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTemplateTest {

    private final Member member = new Member("1", 10000);

    private Connection connection;
    private Connection otherConnection;
    private TransactionTemplate transactionTemplate;
    private MemberRepository memberRepository;

    @BeforeEach
    void setUp() throws SQLException {
        ConnectionUtil.initSchema();
        connection = ConnectionUtil.getConnection();
        otherConnection = ConnectionUtil.getConnection();
        transactionTemplate = new TransactionTemplate(connection);
        memberRepository = new MemberRepository(connection, transactionTemplate);
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
        otherConnection.close();
    }

    @Test
    void commit() throws SQLException {
        transactionTemplate.execute(() -> memberRepository.save(member));

        Member found = new MemberRepository(otherConnection, new TransactionTemplate(otherConnection)).findById(member.getMemberId());
        assertThat(found).usingRecursiveComparison().isEqualTo(member);
        assertThat(connection.getAutoCommit()).isTrue();
    }

    @Test
    void rollback() throws SQLException {
        assertThatThrownBy(() -> transactionTemplate.execute(() -> {
            memberRepository.save(member);
            throw new IllegalStateException("저장 후 실패");
        })).hasMessage("저장 후 실패");

        Member found = new MemberRepository(otherConnection, new TransactionTemplate(otherConnection)).findById(member.getMemberId());
        assertThat(found.getMemberId()).isNull();
        assertThat(connection.getAutoCommit()).isTrue();
    }
}
