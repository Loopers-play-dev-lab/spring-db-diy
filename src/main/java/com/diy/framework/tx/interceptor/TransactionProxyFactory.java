package com.diy.framework.tx.interceptor;

import com.diy.framework.tx.PlatformTransactionManager;
import com.diy.framework.tx.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import net.sf.cglib.proxy.Callback;
import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.NoOp;

import java.lang.reflect.Method;
import java.util.Arrays;

@RequiredArgsConstructor
public class TransactionProxyFactory {

    private static final int TRANSACTION = 0;
    private static final int DELEGATE = 1;
    private static final int NO_OP = 2;

    private final PlatformTransactionManager txManager;

    /**
     * 클래스나 public 메서드에 @Transactional 있는지 검사
     */
    public static boolean isTransactional(Class<?> beanClass) {
        return beanClass.isAnnotationPresent(Transactional.class)
                || Arrays.stream(beanClass.getMethods())
                        .anyMatch(method -> method.isAnnotationPresent(Transactional.class));
    }

    public Object createProxy(Object target, Class<?>[] argumentTypes, Object[] arguments) {
        Class<?> targetClass = target.getClass();
        MethodInterceptor delegate = (obj, method, args, methodProxy) -> methodProxy.invoke(target, args);

        Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(targetClass);
        enhancer.setCallbacks(new Callback[]{
                new TransactionInterceptor(target, txManager), delegate, NoOp.INSTANCE
        });
        enhancer.setCallbackFilter(method -> selectCallback(targetClass, method));

        return enhancer.create(argumentTypes, arguments);
    }

    private static int selectCallback(Class<?> targetClass, Method method) {
        if (method.getDeclaringClass() == Object.class) {
            return NO_OP;
        }

        boolean transactional = targetClass.isAnnotationPresent(Transactional.class)
                || method.isAnnotationPresent(Transactional.class);

        return transactional ? TRANSACTION : DELEGATE;
    }
}
