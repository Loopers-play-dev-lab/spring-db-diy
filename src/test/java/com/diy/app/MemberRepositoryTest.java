package com.diy.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.diy.framework.jdbc.ConnectionProperties;
import com.diy.framework.jdbc.DataAccessException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class MemberRepositoryTest {
    private final MemberRepository memberRepository = new MemberRepository();
    private Connection connection;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection(
                ConnectionProperties.H2_URL, ConnectionProperties.H2_USERNAME, ConnectionProperties.H2_PASSWORD);
        try (Statement statement = connection.createStatement()) {
            statement.execute("runscript from 'classpath:/schema.sql'");
        }
    }

    @AfterEach
    void tearDown() throws SQLException {
        connection.close();
    }

    @Test
    void save() {
        String memberId = "memberA";
        int money = 1000;
        assertThat(memberRepository.findById(connection, memberId)).isNotPresent();

        Member member = new Member(memberId, money);
        Member savedMember = memberRepository.save(connection, member);

        assertThat(savedMember).isNotNull();
        assertThat(savedMember.getMemberId()).isEqualTo(memberId);
        assertThat(savedMember.getMoney()).isEqualTo(money);

        var found = memberRepository.findById(connection, memberId);
        assertThat(found).hasValueSatisfying(m -> {
            assertThat(m.getMemberId()).isEqualTo(memberId);
            assertThat(m.getMoney()).isEqualTo(money);
        });
    }

    @Test
    void saveFailsOnDuplicateId() {
        memberRepository.save(connection, new Member("memberA", 1000));

        assertThatExceptionOfType(DataAccessException.class)
                .isThrownBy(() -> memberRepository.save(connection, new Member("memberA", 2000)))
                .withCauseInstanceOf(SQLException.class);
    }

    @Test
    void findById() {
        String memberId = "memberA";
        Member member = new Member(memberId, 1000);
        memberRepository.save(connection, member);

        var found = memberRepository.findById(connection, memberId);

        assertThat(found).hasValueSatisfying(m -> {
            assertThat(m.getMemberId()).isEqualTo(memberId);
            assertThat(m.getMoney()).isEqualTo(1000);
        });

        assertThat(memberRepository.findById(connection, "noOne")).isNotPresent();
    }

    @Test
    void update() {
        String memberIdA = "memberA";
        Member memberA = new Member(memberIdA, 1000);
        memberRepository.save(connection, memberA);

        String memberIdB = "memberB";
        Member memberB = new Member(memberIdB, 2000);
        memberRepository.save(connection, memberB);

        memberA.setMoney(3000);
        memberRepository.update(connection, memberA);

        assertThat(memberRepository.findById(connection, memberIdA))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(3000));
        assertThat(memberRepository.findById(connection, memberIdB))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(2000));
    }

    @Test
    void updateThrowsWhenMemberDoesNotExist() {
        Member noOne = new Member("does-not-exist", 1000);
        assertThatExceptionOfType(DataAccessException.class)
                .isThrownBy(() -> memberRepository.update(connection, noOne))
                .withNoCause();
    }

    @Test
    void delete() {
        String memberIdA = "memberA";
        Member memberA = new Member(memberIdA, 1000);
        memberRepository.save(connection, memberA);

        String memberIdB = "memberB";
        Member memberB = new Member(memberIdB, 2000);
        memberRepository.save(connection, memberB);

        memberRepository.delete(connection, memberIdA);

        assertThat(memberRepository.findById(connection, memberIdA)).isNotPresent();
        assertThat(memberRepository.findById(connection, memberIdB)).isPresent();
    }

    @Test
    void deleteNonExistingDoesNotThrow() {
        assertThatCode(() -> memberRepository.delete(connection, "noOne")).doesNotThrowAnyException();
    }
}
