package com.diy.framework.tx.support;

import com.diy.framework.tx.TransactionStatus;

@FunctionalInterface
public interface TransactionCallback<T> {

    T doInTransaction(TransactionStatus status);
}
