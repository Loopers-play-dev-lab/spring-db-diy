package com.diy.app;

import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.datasource.DataSourceTransactionManager;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.interceptor.TransactionInterceptor;
import net.sf.cglib.proxy.Enhancer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberServiceTest {

    private static final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    private static final String username = "sa";
    private static final String password = "";

    private final DriverManagerDataSource dataSource = new DriverManagerDataSource(url, username, password);
    private final MemberRepository memberRepository =
            new MemberRepository(new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource)));
    private final PlatformTransactionManager transactionManager = new DataSourceTransactionManager(dataSource);
    private final PointService pointService = createProxy(PointService.class, new PointService(memberRepository),
            new Class[]{MemberRepository.class}, new Object[]{memberRepository});
    private final MemberService cut = createProxy(MemberService.class, new MemberService(memberRepository, pointService),
            new Class[]{MemberRepository.class, PointService.class}, new Object[]{memberRepository, pointService});

    @BeforeEach
    void setUp() throws SQLException {
        try (final Connection connection = DriverManager.getConnection(url, username, password);
             final Statement stmt = connection.createStatement()) {
            stmt.execute("DROP TABLE IF EXISTS member");
            stmt.execute("CREATE TABLE member (member_id varchar(100) PRIMARY KEY, money int)");
        }
    }

    @DisplayName("transfer")
    @Test
    void transfer() throws Exception {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("memberB", 10000));

        cut.transfer("memberA", "memberB", 2000);

        assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(8000);
        assertThat(memberRepository.findById("memberB").getMoney()).isEqualTo(12000);
    }

    @DisplayName("transfer - 이체 중 예외가 발생하면 두 회원의 잔액이 모두 이체 전과 같다")
    @Test
    void transferRollback() throws Exception {
        memberRepository.save(new Member("memberA", 10000));
        memberRepository.save(new Member("ex", 10000));

        assertThatThrownBy(() -> cut.transfer("memberA", "ex", 2000))
                .isInstanceOf(IllegalStateException.class);

        assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(10000);
        assertThat(memberRepository.findById("ex").getMoney()).isEqualTo(10000);
    }

    @DisplayName("join - 가입하면 축하 포인트 100점이 지급된다")
    @Test
    void join() {
        cut.join("memberA");

        assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(100);
    }

    @DisplayName("join - 추천인을 입력하면 추천인에게도 포인트 100점이 지급된다")
    @Test
    void joinWithRecommender() {
        memberRepository.save(new Member("recommender", 1000));

        cut.join("memberA", "recommender");

        assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(100);
        assertThat(memberRepository.findById("recommender").getMoney()).isEqualTo(1100);
    }

    @DisplayName("join - 추천인 포인트 지급이 실패해도 가입은 성공한다")
    @Test
    void joinWithUnknownRecommender() {
        cut.join("memberA", "unknown");

        assertThat(memberRepository.findById("memberA").getMoney()).isEqualTo(100);
    }

    private <T> T createProxy(final Class<T> type, final T target, final Class<?>[] argumentTypes, final Object[] arguments) {
        final Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(type);
        enhancer.setCallback(new TransactionInterceptor(transactionManager, target));
        return type.cast(enhancer.create(argumentTypes, arguments));
    }
}
