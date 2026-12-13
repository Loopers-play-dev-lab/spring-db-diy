package com.diy.practice.week1;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.NoSuchElementException;

import static com.diy.practice.week1.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class MemberJdbcRepositoryTest {

    private final MemberRepository repository = new MemberRepository();
    private Connection con;

    @BeforeEach
    void setUp() throws Exception {
        DataSource dataSource = new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);
        con = dataSource.getConnection();
        try (Statement st = con.createStatement()) {
            st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    @AfterEach
    void tearDown() throws Exception {
        con.close();
    }

    @Test
    @DisplayName("저장한 회원을 조회할 수 있다")
    void saveAndFind() throws Exception {
        repository.save(con, new Member("memberA", 10_000));

        final Member found = repository.findById(con, "memberA");

        assertThat(found.getMemberId()).isEqualTo("memberA");
        assertThat(found.getMoney()).isEqualTo(10_000);
    }

    @Test
    @DisplayName("없는 회원을 조회하면 NoSuchElementException 이 발생한다")
    void findByIdNotFound() {
        assertThatThrownBy(() -> repository.findById(con, "nobody"))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("같은 id 를 두 번 저장하면 SQLException 이 발생한다")
    void saveDuplicate() throws Exception {
        repository.save(con, new Member("memberA", 10_000));

        assertThatThrownBy(() -> repository.save(con, new Member("memberA", 20_000)))
                .isInstanceOf(SQLException.class);
    }

    @Test
    @DisplayName("update 는 1 을 반환하고 금액이 변경된다")
    void update() throws Exception {
        repository.save(con, new Member("memberA", 10_000));

        final int updated = repository.update(con, new Member("memberA", 20_000));

        assertThat(updated).isEqualTo(1);
        assertThat(repository.findById(con, "memberA").getMoney()).isEqualTo(20_000);
    }

    @Test
    @DisplayName("없는 회원을 update 하면 예외 없이 0 을 반환한다")
    void updateNotFound() throws Exception {
        assertThat(repository.update(con, new Member("nobody", 1))).isZero();
    }

    @Test
    @DisplayName("delete 하면 1 을 반환하고 더 이상 조회되지 않는다")
    void delete() throws Exception {
        repository.save(con, new Member("memberA", 10_000));

        assertThat(repository.delete(con, "memberA")).isEqualTo(1);
        assertThatThrownBy(() -> repository.findById(con, "memberA"))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("없는 회원을 delete 하면 예외 없이 0 을 반환한다")
    void deleteNotFound() throws Exception {
        assertThat(repository.delete(con, "nobody")).isZero();
    }

    @Test
    @DisplayName("SQL 인젝션 문자열은 값으로만 취급된다")
    void sqlInjection() throws Exception {
        repository.save(con, new Member("memberA", 10_000));

        assertThatThrownBy(() -> repository.findById(con, "x' or '1'='1"))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("레포지토리는 커넥션을 닫거나 커밋하지 않아 롤백이 가능하다")
    void doesNotCloseOrCommit() throws Exception {
        con.setAutoCommit(false);

        repository.save(con, new Member("memberA", 10_000));
        assertThat(con.isClosed()).isFalse();

        con.rollback();

        assertThatThrownBy(() -> repository.findById(con, "memberA"))
                .isInstanceOf(NoSuchElementException.class);
    }
}
