package com.diy.framework.context;

import com.diy.framework.context.fixture.GreetingConfig;
import com.diy.framework.context.fixture.GreetingFormatter;
import com.diy.framework.context.fixture.GreetingRepository;
import com.diy.framework.context.fixture.GreetingService;
import com.diy.framework.context.fixture.RecordingTransactionManager;
import com.diy.framework.context.fixture.TransactionalGreetingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApplicationContextTest {

    private ApplicationContext applicationContext;

    @BeforeEach
    void setUp() {
        applicationContext = new ApplicationContext("com.diy.framework.context.fixture", "com.diy.framework.transaction.interceptor");
        applicationContext.initialize();
    }

    @Test
    @DisplayName("@Component 클래스를 빈으로 등록한다")
    void Component_클래스를_빈으로_등록한다() {
        assertThat(applicationContext.getBean(GreetingRepository.class)).isNotNull();
    }

    @Test
    @DisplayName("생성자 파라미터에 맞는 빈을 주입한다")
    void 생성자_파라미터에_맞는_빈을_주입한다() {
        final GreetingService service = applicationContext.getBean(GreetingService.class);

        assertThat(service.getGreetingRepository()).isSameAs(applicationContext.getBean(GreetingRepository.class));
        assertThat(service.greet()).isEqualTo("hello");
    }

    @Test
    @DisplayName("@Bean 메서드는 반환 타입으로 등록한다")
    void Bean_메서드는_반환_타입으로_등록한다() {
        final GreetingFormatter formatter = applicationContext.getBean(GreetingFormatter.class);

        assertThat(formatter.format("hello")).isEqualTo("[hello]");
    }

    @Test
    @DisplayName("같은 빈을 여러 번 꺼내도 동일한 인스턴스다")
    void 같은_빈을_여러_번_꺼내도_동일한_인스턴스다() {
        assertThat(applicationContext.getBean(GreetingRepository.class))
                .isSameAs(applicationContext.getBean(GreetingRepository.class));
    }

    @Test
    @DisplayName("이름으로도 꺼낼 수 있다")
    void 이름으로도_꺼낼_수_있다() {
        assertThat(applicationContext.getBean("GreetingConfig")).isInstanceOf(GreetingConfig.class);
        assertThat(applicationContext.getBean("greetingFormatter")).isInstanceOf(GreetingFormatter.class);
    }

    @Test
    @DisplayName("@Transactional 이 붙은 빈은 프록시로 등록한다")
    void Transactional_이_붙은_빈은_프록시로_등록한다() {
        final TransactionalGreetingService service = applicationContext.getBean(TransactionalGreetingService.class);

        assertThat(service.getClass()).isNotEqualTo(TransactionalGreetingService.class);
        assertThat(service.getClass().getSuperclass()).isEqualTo(TransactionalGreetingService.class);
    }

    @Test
    @DisplayName("@Transactional 메서드는 트랜잭션 안에서 실행된다")
    void Transactional_메서드는_트랜잭션_안에서_실행된다() {
        final TransactionalGreetingService service = applicationContext.getBean(TransactionalGreetingService.class);
        final RecordingTransactionManager transactionManager = applicationContext.getBean(RecordingTransactionManager.class);

        assertThat(service.greet()).isEqualTo("hello");
        assertThatThrownBy(service::fail).isInstanceOf(IllegalStateException.class);

        assertThat(transactionManager.getEvents()).containsExactly("begin", "commit", "begin", "rollback");
    }

    @Test
    @DisplayName("@Transactional 이 없는 메서드는 트랜잭션 없이 원본을 호출한다")
    void Transactional_이_없는_메서드는_트랜잭션_없이_원본을_호출한다() {
        final TransactionalGreetingService service = applicationContext.getBean(TransactionalGreetingService.class);
        final RecordingTransactionManager transactionManager = applicationContext.getBean(RecordingTransactionManager.class);

        assertThat(service.greetWithoutTransaction()).isEqualTo("hello");

        assertThat(transactionManager.getEvents()).isEmpty();
    }
}
