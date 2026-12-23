package com.diy.framework.transaction;

import java.util.function.Consumer;

public class TransactionTemplate {
	private final PlatformTransactionManager transactionManager;

	public TransactionTemplate(PlatformTransactionManager transactionManager) {
		this.transactionManager = transactionManager;
	}

	public <T> T execute(TransactionCallback<T> action){
		TransactionStatus status = transactionManager.getTransaction(new TransactionDefinition());
		T result;
		try {
			result = action.doInTransaction(status);
		}catch (RuntimeException|Error e){
			transactionManager.rollback(status);
			throw e;
		}
		transactionManager.commit(status);
		return result;
	}

	public void executeWithoutResult(Consumer<TransactionStatus> action){
		execute(status ->  {
			action.accept(status);
			return null;
		});
	}
}
