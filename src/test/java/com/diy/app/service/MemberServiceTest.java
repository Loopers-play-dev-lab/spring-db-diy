package com.diy.app.service;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.datasource.DataSourceTransactionManager;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.datasource.BasicConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.trasaction.support.TransactionSynchronizationManager;
import com.diy.framework.trasaction.support.TransactionTemplate;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static com.diy.practice.week1.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private static DataSource dataSource;
    private static MemberRepository repository;
    private static MemberService service;

    @BeforeAll
    static void init() throws Exception {
        dataSource = new BasicConnectionPool(new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD));
        repository = new MemberRepository(new JdbcTemplate(dataSource));
        service = new MemberService(repository, new TransactionTemplate(new DataSourceTransactionManager(dataSource)));
    }

    @BeforeEach
    void resetSchema() throws Exception {
        try (Connection con = dataSource.getConnection();
             Statement st = con.createStatement()) {
            st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    @Test
    @DisplayName("이체에 성공하면 두 회원의 잔액이 모두 바뀐다")
    void transferCommits() {
        repository.save(new Member("memberA", 10_000));
        repository.save(new Member("memberB", 10_000));

        service.transfer("memberA", "memberB", 3_000);

        assertThat(repository.findById("memberA").getMoney()).isEqualTo(7_000);
        assertThat(repository.findById("memberB").getMoney()).isEqualTo(13_000);
    }

    @Test
    @DisplayName("이체 도중 실패하면 출금도 롤백되고 예외가 호출자에게 전파된다")
    void transferRollsBack() {
        repository.save(new Member("memberA", 10_000));

        // 수신자가 없어서 출금(update) 이후에 NPE 가 발생한다
        assertThatThrownBy(() -> service.transfer("memberA", "nobody", 3_000))
                .isInstanceOf(NullPointerException.class);

        assertThat(repository.findById("memberA").getMoney()).isEqualTo(10_000);
    }

    @Test
    @DisplayName("트랜잭션이 끝나면 스레드에 바인딩된 커넥션이 해제된다")
    void unbindAfterTransaction() {
        repository.save(new Member("memberA", 10_000));
        repository.save(new Member("memberB", 10_000));

        service.transfer("memberA", "memberB", 1_000);
        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();

        assertThatThrownBy(() -> service.transfer("memberA", "nobody", 1_000));
        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
    }

    @Test
    @DisplayName("풀 크기보다 많이 이체해도 커넥션이 반납된다")
    void transferReleasesConnections() {
        repository.save(new Member("memberA", 100_000));
        repository.save(new Member("memberB", 0));

        for (int i = 0; i < 50; i++) {
            service.transfer("memberA", "memberB", 1);
        }
        for (int i = 0; i < 50; i++) {
            assertThatThrownBy(() -> service.transfer("memberA", "nobody", 1));
        }

        assertThat(repository.findById("memberA").getMoney()).isEqualTo(99_950);
        assertThat(repository.findById("memberB").getMoney()).isEqualTo(50);
    }
}
