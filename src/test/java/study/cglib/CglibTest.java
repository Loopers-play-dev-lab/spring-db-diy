package study.cglib;

import net.sf.cglib.proxy.Callback;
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
        enhancer.setSuperclass(Greeter.class); // 부모 클래스 지정
        enhancer.setCallback(NoOp.INSTANCE); // 호출 후 할 일
        Greeter proxy = (Greeter) enhancer.create(); // 클래스 생성 + 인스턴스 생성

        System.out.println("클래스 이름 = " + proxy.getClass().getName());
        System.out.println("부모 클래스 = " + proxy.getClass().getSuperclass());
    }

    @Test
    @DisplayName("메서드 호출 앞뒤에 로그 출력")
    void interceptMethod() {
        // obj: 프록시 자신 (`invokeSuper`에 넘김)
        // method: `hello` 메서드 정보
        // args: `cglibTest` (호출할 때 넘긴 인자)
        // methodProxy: 원본 호출 도구 (`invokeSuper`로 원본 실행)

        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            System.out.println("before = " + method.getName());
            Object rs = methodProxy.invokeSuper(obj, args);// 원본 메서드 호출
            System.out.println("after = " + method.getName());
            return rs;
        });
        Greeter proxy = (Greeter) enhancer.create();
        String rs = proxy.hello("cglibTest");
        assertThat(rs).isEqualTo("anonymous: hello, cglibTest");
    }
    
    @Test
    @DisplayName("정상 종료면 commit, 예외면 rollback 출력")
    void commitOrRollback() {
        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            Object rs;
            try {
                rs = methodProxy.invokeSuper(obj, args); // 원본 메서드 호출
            } catch (Throwable t) {
                System.out.println("[rollback] = " + method.getName());
                throw t; // 예외 다시 던짐
            }
            System.out.println("[commit] = " + method.getName());
            return rs;
        });
        Greeter proxy = (Greeter) enhancer.create();

        // commit
        assertThat(proxy.hello("cglibTest")).isEqualTo("anonymous: hello, cglibTest");

        // rollback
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

        Greeter proxy = (Greeter) enhancer.create(
                new Class[]{String.class}, // 어떤 생성자를 쓸지
                new Object[]{"proxy"} // 그 생성자에 넘길 값
        );

        String rs = proxy.hello("cglibTest");
        System.out.println(rs);

        assertThat(rs).isEqualTo("proxy: hello, cglibTest");
    }

    @Test
    @DisplayName("invokeSuper와 invoke의 가로채기 횟수 비교")
    void invokeSuperVsInvoke() {
        Greeter target = new Greeter();

        // 방식 A - 프록시 객체
        AtomicInteger countA = new AtomicInteger();
        Enhancer enhancerA = new Enhancer();
        enhancerA.setSuperclass(Greeter.class);
        enhancerA.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            countA.incrementAndGet();
            System.out.println("A = " + method.getName());
            return methodProxy.invokeSuper(obj, args);
        });
        Greeter proxyA = (Greeter) enhancerA.create();

        // 방식 B - target 객체
        AtomicInteger countB = new AtomicInteger();
        Enhancer enhancerB = new Enhancer();
        enhancerB.setSuperclass(Greeter.class);
        enhancerB.setCallback((MethodInterceptor) (obj, method, args, methodProxy) -> {
            countB.incrementAndGet();
            System.out.println("B = " + method.getName());
            return methodProxy.invoke(target, args);
        });
        Greeter proxyB = (Greeter) enhancerB.create();

        proxyA.helloTwice("cglibTest");
        proxyB.helloTwice("cglibTest");

        System.out.println("A = " + countA.get() + ", B = " + countB.get());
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

        proxy.bye();
        assertThat(count.get()).isEqualTo(0);

        Enhancer enhancer2 = new Enhancer();
        enhancer2.setSuperclass(FinalGreeter.class);
        enhancer2.setCallback(NoOp.INSTANCE);

        assertThatThrownBy(enhancer2::create)
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("@Logging이 붙은 메서드만 가로채기")
    void filterByAnnotation() {
        MethodInterceptor logging = (obj, method, args, methodProxy) -> {
            System.out.println("[log] = " + method.getName());
            return methodProxy.invokeSuper(obj, args);
        };

        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(Greeter.class);
        enhancer.setCallbacks(new Callback[]{logging, NoOp.INSTANCE});
        enhancer.setCallbackFilter(method -> method.isAnnotationPresent(Logging.class) ? 0 : 1);
        Greeter proxy = (Greeter) enhancer.create();

        System.out.println("hello()");
        proxy.hello("cglibTest");

        System.out.println("helloTwice()");
        proxy.helloTwice("cglibTest");
    }

}
