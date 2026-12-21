package com.diy.framework.jdbc;

import java.sql.Connection;
import java.util.HashMap;
import java.util.Map;

public class TransactionSynchronizationManager {
	private static final ThreadLocal<Map<DataSource, Connection>>  resources = ThreadLocal.withInitial(HashMap::new);

	private TransactionSynchronizationManager() {}

	public static Connection getResource(DataSource key){
		return resources.get().get(key);
	}

	public static void bindResource(DataSource key,Connection value){
		if(resources.get().containsKey(key)){
			throw new IllegalStateException("이미 존재하는 key입니다. key="+key);
		}
		resources.get().put(key,value);
	}

	public static Connection unbindResource(DataSource key){
		Map<DataSource, Connection> map = resources.get();
		Connection cn = map.remove(key);
		if(map.isEmpty()){
			resources.remove();
		}
		return cn;
	}
}
