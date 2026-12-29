package study.cglib;

import net.sf.cglib.proxy.Callback;
import net.sf.cglib.proxy.CallbackFilter;
import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.NoOp;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

public class CglibTest {

    @Test
    @DisplayName("Greeter 프록시 생성")
    void createProxy() {
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallback(NoOp.INSTANCE);

        Greeter proxy = (Greeter) enhancer.create();

        System.out.println("class = " + proxy.getClass().getName());
        System.out.println("superclass = " + proxy.getClass().getSuperclass());
        System.out.println("hello = " + proxy.hello("world"));

        assertThat(proxy.getClass()).isNotEqualTo(Greeter.class);
        assertThat(proxy.getClass().getSuperclass()).isEqualTo(Greeter.class);
        assertThat(proxy).isInstanceOf(Greeter.class);
        assertThat(proxy.hello("world")).isEqualTo("anonymous: hello, world");
    }

    @Test
    @DisplayName("메서드 호출 앞뒤에 로그 출력")
    void interceptMethod() {
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            System.out.println("[before] " + method.getName());
            Object result = methodProxy.invokeSuper(obj, args);
            System.out.println("[after] " + method.getName());
            return result;
        });

        Greeter proxy = (Greeter) enhancer.create();

        assertThat(proxy.hello("world")).isEqualTo("anonymous: hello, world");
    }

    @Test
    @DisplayName("정상 종료면 commit, 예외면 rollback 출력")
    void commitOrRollback() {
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            try {
                Object result = methodProxy.invokeSuper(obj, args);
                System.out.println("[commit] " + method.getName());
                return result;
            } catch (Throwable e) {
                System.out.println("[rollback] " + method.getName());
                throw e;
            }
        });

        Greeter proxy = (Greeter) enhancer.create();

        assertThat(proxy.hello("world")).isEqualTo("anonymous: hello, world");
        assertThatThrownBy(proxy::fail)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("실패");
    }

    @Test
    @DisplayName("인자를 가진 생성자로 프록시 생성")
    void createWithArgs() {
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallback(NoOp.INSTANCE);

        Greeter proxy = (Greeter) enhancer.create(new Class[]{String.class}, new Object[]{"proxy"});

        assertThat(proxy.hello("world")).isEqualTo("proxy: hello, world");
    }

    @Test
    @DisplayName("invokeSuper 와 invoke 의 가로채기 횟수 비교")
    void invokeSuperVsInvoke() {
        Greeter target = new Greeter();

        AtomicInteger superCount = new AtomicInteger();
        Enhancer superEnhancer = new Enhancer();
        superEnhancer.setSuperclass(Greeter.class);
        superEnhancer.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            superCount.incrementAndGet();
            return methodProxy.invokeSuper(obj, args);
        });
        Greeter superProxy = (Greeter) superEnhancer.create();

        AtomicInteger invokeCount = new AtomicInteger();
        Enhancer invokeEnhancer = new Enhancer();
        invokeEnhancer.setSuperclass(Greeter.class);
        invokeEnhancer.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            invokeCount.incrementAndGet();
            return methodProxy.invoke(target, args);
        });
        Greeter invokeProxy = (Greeter) invokeEnhancer.create();

        superProxy.helloTwice("world");
        invokeProxy.helloTwice("world");

        System.out.println("invokeSuper = " + superCount.get() + ", invoke = " + invokeCount.get());
        assertThat(superCount.get()).isEqualTo(3);
        assertThat(invokeCount.get()).isEqualTo(1);
    }

    @Test
    @DisplayName("final 메서드와 final 클래스는 프록시가 가로챌 수 없다")
    void finalLimit() {
        AtomicInteger count = new AtomicInteger();
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            count.incrementAndGet();
            return methodProxy.invokeSuper(obj, args);
        });
        Greeter proxy = (Greeter) enhancer.create();

        assertThat(proxy.bye()).isEqualTo("anonymous: bye");
        assertThat(count.get()).isZero();

        Enhancer finalEnhancer = new Enhancer();
        finalEnhancer.setSuperclass(FinalGreeter.class);
        finalEnhancer.setCallback(NoOp.INSTANCE);

        assertThatThrownBy(finalEnhancer::create)
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("@Logging 이 붙은 메서드만 가로채기")
    void filterByAnnotation() {
        AtomicInteger count = new AtomicInteger();
        MethodInterceptor logging = (obj, method, args, methodProxy) -> {
            count.incrementAndGet();
            System.out.println("[log] " + method.getName());
            return methodProxy.invokeSuper(obj, args);
        };

        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallbacks(new Callback[]{logging, NoOp.INSTANCE});
        enhancer.setCallbackFilter((CallbackFilter) method -> method.isAnnotationPresent(Logging.class) ? 0 : 1);
        Greeter proxy = (Greeter) enhancer.create();

        proxy.hello("world");
        proxy.helloTwice("world");

        assertThat(count.get()).isEqualTo(3);
    }
}
