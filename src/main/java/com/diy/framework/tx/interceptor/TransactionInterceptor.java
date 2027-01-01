package com.diy.framework.tx.interceptor;

import com.diy.framework.tx.PlatformTransactionManager;
import com.diy.framework.tx.TransactionStatus;
import com.diy.framework.tx.annotation.Propagation;
import com.diy.framework.tx.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;

import java.lang.reflect.Method;

/**
 * 원본 메서드 호출 앞뒤에서 트랜잭션 시작, 커밋, 롤백을 대신 처리
 */
@RequiredArgsConstructor
public class TransactionInterceptor implements MethodInterceptor {

    private final Object target;
    private final PlatformTransactionManager txManager;

    @Override
    public Object intercept(Object obj, Method method, Object[] args, MethodProxy methodProxy) throws Throwable {
        TransactionStatus status = txManager.getTransaction(findPropagation(method));
        Object result;

        try {
            result = methodProxy.invoke(target, args); // 원본에 위임
        } catch (Throwable t) {
            rollbackOnException(status, t);
            throw t;
        }
        txManager.commit(status);
        return result;
    }

    private Propagation findPropagation(Method method) {
        Transactional transactional = method.getAnnotation(Transactional.class);
        if (transactional == null) {
            transactional = target.getClass().getAnnotation(Transactional.class);
        }

        return transactional.propagation();
    }

    private void rollbackOnException(TransactionStatus status, Throwable originException) {
        try {
            txManager.rollback(status);
        } catch (RuntimeException | Error e) {
            originException.addSuppressed(e);
        }
    }
}
