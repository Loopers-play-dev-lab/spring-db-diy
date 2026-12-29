package com.diy.framework.transaction.interceptor;

import com.diy.framework.beans.factory.config.BeanPostProcessor;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.annotation.Transactional;
import net.sf.cglib.proxy.Callback;
import net.sf.cglib.proxy.Enhancer;
import net.sf.cglib.proxy.Factory;
import net.sf.cglib.proxy.MethodInterceptor;
import org.objenesis.Objenesis;
import org.objenesis.ObjenesisStd;

import java.lang.reflect.Method;
import java.util.Arrays;

/**
 * {@code @Transactional} 이 붙은 빈을 원본을 감싼 CGLIB 프록시로 바꾼다.
 * <p>
 * 후처리기는 만들어진 빈만 받으므로 프록시 생성자에 넘길 인자가 없다.
 * 그래서 생성자를 호출하지 않고 인스턴스를 만드는 Objenesis 를 쓴다.
 */
@Component
public class TransactionProxyCreator implements BeanPostProcessor {

    private final PlatformTransactionManager transactionManager;
    private final Objenesis objenesis = new ObjenesisStd();

    public TransactionProxyCreator(final PlatformTransactionManager transactionManager) {
        this.transactionManager = transactionManager;
    }

    @Override
    public Object postProcessAfterInitialization(final Object bean, final String beanName) {
        if (!hasTransactional(bean.getClass())) {
            return bean;
        }

        final Enhancer enhancer = new Enhancer();
        enhancer.setSuperclass(bean.getClass());
        enhancer.setCallbackTypes(new Class[]{MethodInterceptor.class, MethodInterceptor.class});
        enhancer.setCallbackFilter(method -> isTransactional(method) ? 0 : 1);

        final Class<?> proxyClass = enhancer.createClass();
        final Factory proxy = (Factory) objenesis.newInstance(proxyClass);
        proxy.setCallbacks(new Callback[]{
                new TransactionInterceptor(transactionManager, bean),
                (MethodInterceptor) (obj, method, args, methodProxy) -> methodProxy.invoke(bean, args)
        });

        return proxy;
    }

    private boolean hasTransactional(final Class<?> beanClass) {
        return beanClass.isAnnotationPresent(Transactional.class)
                || Arrays.stream(beanClass.getDeclaredMethods()).anyMatch(method -> method.isAnnotationPresent(Transactional.class));
    }

    private boolean isTransactional(final Method method) {
        return method.isAnnotationPresent(Transactional.class)
                || method.getDeclaringClass().isAnnotationPresent(Transactional.class);
    }
}
