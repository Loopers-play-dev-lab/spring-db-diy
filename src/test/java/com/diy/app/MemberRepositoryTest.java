package com.diy.app;

import com.diy.framework.context.ConnectionConst;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    private final MemberRepository memberRepository = new MemberRepository();
    private Connection connection;

    @BeforeEach
    void setUp() throws SQLException {
        connection = DriverManager.getConnection(ConnectionConst.H2_URL, ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD);
        final String sql = "create table member (member_id varchar(20) not null, money int not null default 0, primary key (member_id))";
        PreparedStatement preparedStatement = null;

        try {
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.executeUpdate();
        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
        }
    }

    @AfterEach
    void tearDown() throws SQLException {
        if (connection != null) {
            connection.close();
        }
    }

    @Test
    void 저장한_회원을_조회하기() throws SQLException {
        memberRepository.save(connection, new Member("memberA", 10000));

        Member memberA = memberRepository.findById(connection, "memberA").orElseThrow();

        assertThat(memberA.getMemberId()).isEqualTo("memberA");
        assertThat(memberA.getMoney()).isEqualTo(10000);

    }

    @Test
    void 회원의_잔액_변경_후_1행이_바뀜_조회하기() throws SQLException {
        memberRepository.save(connection, new Member("memberA", 10000));

        int count = memberRepository.update(connection, 20000, "memberA");

        assertThat(count).isEqualTo(1);
        assertThat(memberRepository.findById(connection, "memberA").orElseThrow().getMoney()).isEqualTo(20000);
    }

    @Test
    void 회원을_삭제_후_조회하면_비어있다() throws SQLException {
        memberRepository.save(connection, new Member("memberA", 10000));

        int count = memberRepository.delete(connection, "memberA");

        assertThat(count).isEqualTo(1);
        assertThat(memberRepository.findById(connection, "memberA")).isEmpty();
    }

    @Test
    void 없는_회원을_삭제하면_0행이_지워진다() throws SQLException {
        assertThat(memberRepository.delete(connection, "없는회원")).isEqualTo(0);
    }


}