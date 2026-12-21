package com.diy.framework.transaction.support;

import java.util.function.Supplier;

import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;

public class TransactionTemplate {

	private final PlatformTransactionManager transactionManager;

	public TransactionTemplate(final PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}

	public <T> T execute(final Supplier<T> action) {
		final TransactionStatus status = transactionManager.getTransaction();
		final T result;
		try {
			result = action.get();
		} catch (Throwable e) {
			transactionManager.rollback(status);
			throw e;
		}
		transactionManager.commit(status);
		return result;
	}

	public void executeWithoutResult(final Runnable action) {
		execute(() -> {
			action.run();
			return null;
		});
	}
}
