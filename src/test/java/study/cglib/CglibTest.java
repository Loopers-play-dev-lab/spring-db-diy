package study.cglib;

import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.NoOp;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
        Assertions.assertThat(rs).isEqualTo("anonymous: hello, cglibTest");
    }

}
