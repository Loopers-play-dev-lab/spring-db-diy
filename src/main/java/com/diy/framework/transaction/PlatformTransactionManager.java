package com.diy.framework.transaction;

public interface PlatformTransactionManager {
	TransactionStatus getTransaction(TransactionDefinition definition);

	void commit(TransactionStatus status);

	void rollback(TransactionStatus status);
}
