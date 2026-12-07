package com.diy.app;

import org.junit.jupiter.api.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {

    private static final String URL = "jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
    private Connection conn;

    private final String memberId = "memberA";
    private final int money = 100;

    private final MemberRepository memberRepository = new MemberRepository();

    @BeforeEach
    void setUp() throws SQLException {
        conn = DriverManager.getConnection(URL, "sa", "");
    }

    @AfterEach
    void tearDown() throws SQLException {
        conn.close();
    }

    @Test
    @DisplayName("회원을 저장하고 ID로 조회합니다.")
    void save() throws SQLException {
        memberRepository.save(conn, new Member(memberId, money));

        assertThat(memberRepository.findById(conn, memberId))
                .hasValueSatisfying(m -> {assertThat(m.getMemberId()).isEqualTo(memberId);
                    assertThat(m.getMoney()).isEqualTo(money);});
    }

    @Test
    @DisplayName("회원 잔액을 수정할 수 있다")
    void update() throws SQLException {
        memberRepository.save(conn, new Member(memberId, money));

        int update = memberRepository.update(conn, new Member(memberId, 200));

        assertThat(update).isEqualTo(1);
        assertThat(memberRepository.findById(conn, memberId))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(200));
    }

    @Test
    @DisplayName("회원을 삭제하면 조회되지 않는다.")
    void delete() throws SQLException {
        memberRepository.save(conn, new Member(memberId, money));

        memberRepository.delete(conn, memberId);

        assertThat(memberRepository.findById(conn, memberId)).isEmpty();
    }

    @Test
    @DisplayName("존재하지 않는 ID로 조회하면 빈 Optional이 반환된다.")
    void findByIdNotFound() throws SQLException {
        assertThat(memberRepository.findById(conn, "nonExistent")).isEmpty();
    }

    @Test
    @DisplayName("존재하지 않는 회원을 수정하면 0이 반환된다.")
    void updateNotFound() throws SQLException {
        int update = memberRepository.update(conn, new Member("nonExistent", 200));

        assertThat(update).isZero();
    }
}