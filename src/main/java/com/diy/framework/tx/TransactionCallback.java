package com.diy.framework.tx;

@FunctionalInterface
public interface TransactionCallback<T> {

    T doInTransaction(TransactionStatus status);
}
