package com.diy.app;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

class MemberRepositoryTest {
    private final DataSource dataSource = new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);
    private final MemberRepository memberRepository = new MemberRepository(dataSource);

    @BeforeEach
    void setUp() throws SQLException {
        try (final Connection connection = dataSource.getConnection();
            final PreparedStatement statement = connection.prepareStatement("runscript from 'classpath:schema.sql'")) {
            statement.execute();
        }
    }

    @Test
    @DisplayName("저장한 회원을 아이디로 조회한다")
    void 저장한_회원을_아이디로_조회한다() throws SQLException {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("memberB", 500));

        final Member found = memberRepository.findById("memberA").orElseThrow();

        assertThat(found.getMemberId()).isEqualTo("memberA");
        assertThat(found.getMoney()).isEqualTo(10000);
    }

    @Test
    @DisplayName("없는 회원을 조회하면 비어 있다")
    void 없는_회원을_조회하면_비어있다() throws SQLException {
        assertThat(memberRepository.findById("nobody")).isEmpty();
    }

    @Test
    @DisplayName("해당 회원의 잔액만 수정한다")
    void 해당_회원의_잔액만_수정한다() throws SQLException {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("memberB", 500));

        memberRepository.update(new Member("memberA", 20000));

        assertThat(memberRepository.findById("memberA").orElseThrow().getMoney()).isEqualTo(20000);
        assertThat(memberRepository.findById("memberB").orElseThrow().getMoney()).isEqualTo(500);
    }

    @Test
    @DisplayName("삭제한 회원은 조회되지 않는다")
    void 삭제한_회원은_조회되지_않는다() throws SQLException {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.delete("memberA");
        assertThat(memberRepository.findById("memberA")).isEmpty();
    }
}