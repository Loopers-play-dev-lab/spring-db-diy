package com.diy.framework.transaction.interceptor;

import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;
import com.diy.framework.transaction.annotation.Propagation;
import com.diy.framework.transaction.annotation.Transactional;
import net.sf.cglib.proxy.MethodInterceptor;
import net.sf.cglib.proxy.MethodProxy;

import java.lang.reflect.Method;

public class TransactionInterceptor implements MethodInterceptor {

    private final PlatformTransactionManager transactionManager;
    private final Object target;

    public TransactionInterceptor(final PlatformTransactionManager transactionManager, final Object target) {
        this.transactionManager = transactionManager;
        this.target = target;
    }

    @Override
    public Object intercept(final Object obj, final Method method, final Object[] args, final MethodProxy methodProxy) throws Throwable {
        final TransactionStatus status = transactionManager.getTransaction(resolvePropagation(method));
        final Object result;
        try {
            result = methodProxy.invoke(target, args);
        } catch (Throwable e) {
            transactionManager.rollback(status);
            throw e;
        }
        transactionManager.commit(status);
        return result;
    }

    private Propagation resolvePropagation(final Method method) {
        Transactional transactional = method.getAnnotation(Transactional.class);
        if (transactional == null) {
            transactional = method.getDeclaringClass().getAnnotation(Transactional.class);
        }
        return transactional == null ? Propagation.REQUIRED : transactional.propagation();
    }
}
