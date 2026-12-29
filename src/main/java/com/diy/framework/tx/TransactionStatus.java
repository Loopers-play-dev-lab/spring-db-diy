package com.diy.framework.tx;

/**
 * 진행 중인 트랜잭션을 가르킴
 */
public interface TransactionStatus {

    boolean isCompleted();
}
