package study.cglib;

import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.NoOp;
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

}
