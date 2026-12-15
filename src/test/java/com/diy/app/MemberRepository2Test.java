package com.diy.app;

import com.diy.config.ConnectionConst;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepository2Test {

    private NamedParameterJdbcTemplate namedParameterJdbcTemplate;
    private MemberRepository2 memberRepository;
    private ConnectionPool connectionPool;

    @BeforeEach
    void setUp() throws SQLException {
        final String sql = "create table member (member_id varchar(20) not null, money int not null default 0, primary key (member_id))";
        connectionPool = new ConnectionPool(
                new DriverManagerDataSource(
                        ConnectionConst.H2_URL, ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD
                ), 1, 1);
        namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(new JdbcTemplate(connectionPool));
        memberRepository = new MemberRepository2(namedParameterJdbcTemplate);

        Connection connection = null;
        PreparedStatement preparedStatement = null;

        try {
            connection = connectionPool.getConnection();
            preparedStatement = connection.prepareStatement(sql);
            preparedStatement.executeUpdate();
        } finally {
            if (preparedStatement != null) {
                preparedStatement.close();
            }
            if (connection != null) {
                connection.close();   // 풀로 반납
            }
        }
    }

    @AfterEach
    void tearDown() {
        if (connectionPool != null) {
            connectionPool.shutdown();
        }
    }

    @Test
    void 저장한_회원을_조회하기() throws SQLException {
        memberRepository.save(new Member("memberA", 10000));

        Member memberA = memberRepository.findById("memberA").orElseThrow();

        assertThat(memberA.getMemberId()).isEqualTo("memberA");
        assertThat(memberA.getMoney()).isEqualTo(10000);

    }

    @Test
    void 회원의_잔액_변경_후_1행이_바뀜_조회하기() throws SQLException {
        memberRepository.save(new Member("memberA", 10000));

        int count = memberRepository.update(20000, "memberA");

        assertThat(count).isEqualTo(1);
        assertThat(memberRepository.findById("memberA").orElseThrow().getMoney()).isEqualTo(20000);
    }

    @Test
    void 회원을_삭제_후_조회하면_비어있다() throws SQLException {
        memberRepository.save(new Member("memberA", 10000));

        int count = memberRepository.delete("memberA");

        assertThat(count).isEqualTo(1);
        assertThat(memberRepository.findById("memberA")).isEmpty();
    }

    @Test
    void 없는_회원을_삭제하면_0행이_지워진다() throws SQLException {
        assertThat(memberRepository.delete("없는회원")).isEqualTo(0);
    }


}