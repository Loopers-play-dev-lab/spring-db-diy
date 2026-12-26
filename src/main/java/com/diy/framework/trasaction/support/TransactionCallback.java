package com.diy.framework.trasaction.support;

import com.diy.framework.trasaction.TransactionStatus;

@FunctionalInterface
public interface TransactionCallback<T> {
    T doInTransaction(TransactionStatus status);
}
