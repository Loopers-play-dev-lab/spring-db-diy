package com.diy.framework.transaction;

public interface PlatformTransactionManager {

	TransactionStatus getTransaction();

	void commit(final TransactionStatus status);

	void rollback(final TransactionStatus status);
}
