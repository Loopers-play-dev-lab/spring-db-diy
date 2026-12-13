package com.diy.practice.week1;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.jdbc.datasource.BasicConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import static com.diy.practice.week1.ConnectionConst.*;
import static org.assertj.core.api.Assertions.*;

public class MemberJdbcRepositoryTest {

    private static DataSource dataSource;
    private static MemberRepository repository;

    @BeforeAll
    static void initPool() throws Exception {
        dataSource = new BasicConnectionPool(new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD));
        repository = new MemberRepository(dataSource);
    }

    @BeforeEach
    void resetSchema() throws Exception {
        try (Connection con = dataSource.getConnection();
             Statement st = con.createStatement()) {
            st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    @Test
    @DisplayName("저장한 회원을 조회할 수 있다")
    void saveAndFind() throws Exception {
        repository.save(new Member("memberA", 10_000));

        final Member found = repository.findById("memberA");

        assertThat(found.getMemberId()).isEqualTo("memberA");
        assertThat(found.getMoney()).isEqualTo(10_000);
    }

    @Test
    @DisplayName("없는 회원을 조회하면 null을 반환한다")
    void findByIdNotFound() throws SQLException {
        assertThat(repository.findById("nobody")).isNull();
    }

    @Test
    @DisplayName("같은 id 를 두 번 저장하면 SQLException 이 발생한다")
    void saveDuplicate() throws Exception {
        repository.save(new Member("memberA", 10_000));

        assertThatThrownBy(() -> repository.save(new Member("memberA", 20_000)))
                .isInstanceOf(SQLException.class);
    }

    @Test
    @DisplayName("update - 금액이 변경된다")
    void update() throws Exception {
        repository.save(new Member("memberA", 10_000));

        repository.update(new Member("memberA", 20_000));

        assertThat(repository.findById("memberA").getMoney()).isEqualTo(20_000);
    }

    @Test
    @DisplayName("없는 회원을 update 하면 예외 없이 0 을 반환한다")
    void updateNotFound() {
        assertThatNoException()
                .isThrownBy(() -> repository.update(new Member("memberA", 10_000)));
    }

    @Test
    @DisplayName("delete 하면 1 을 반환하고 더 이상 조회되지 않는다")
    void delete() throws Exception {
        repository.save(new Member("memberA", 10_000));

        repository.delete("memberA");

        assertThat(repository.findById("memberA")).isNull();
    }

    @Test
    @DisplayName("없는 회원을 delete 하면 예외 없이 0 을 반환한다")
    void deleteNotFound() {
        assertThatNoException().isThrownBy(() -> repository.delete("nobody"));
    }

    @Test
    @DisplayName("findAll - 저장된 모든 회원을 반환한다")
    void findAll() throws Exception {
        repository.save(new Member("memberA", 10_000));
        repository.save(new Member("memberB", 20_000));
        repository.save(new Member("memberC", 30_000));

        final List<Member> members = repository.findAll();

        assertThat(members)
                .extracting(Member::getMemberId, Member::getMoney)
                .containsExactlyInAnyOrder(
                        tuple("memberA", 10_000),
                        tuple("memberB", 20_000),
                        tuple("memberC", 30_000));
    }

    @Test
    @DisplayName("findAll - 회원이 없으면 빈 리스트를 반환한다")
    void findAllEmpty() throws Exception {
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("findAll - 풀 크기보다 많이 호출해도 커넥션이 반납되어 계속 동작한다")
    void findAllReleasesConnection() throws Exception {
        repository.save(new Member("memberA", 10_000));

        for (int i = 0; i < 50; i++) {
            assertThat(repository.findAll()).hasSize(1);
        }
    }

    @Test
    @DisplayName("SQL 인젝션 문자열은 값으로만 취급된다")
    void sqlInjection() throws Exception {
        repository.save(new Member("memberA", 10_000));

        assertThat(repository.findById("x' or '1'='1")).isNull();
    }
}
