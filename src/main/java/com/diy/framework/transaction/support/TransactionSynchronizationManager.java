package com.diy.framework.transaction.support;

import java.util.HashMap;
import java.util.Map;

public abstract class TransactionSynchronizationManager {

    private static final ThreadLocal<Map<Object, Object>> resources = ThreadLocal.withInitial(HashMap::new);

    public static Object getResource(final Object key) {
        return resources.get().get(key);
    }

    public static void bindResource(final Object key, final Object value) {
        resources.get().put(key, value);
    }

    public static Object unbindResource(final Object key) {
        final Map<Object, Object> map = resources.get();
        final Object value = map.remove(key);
        if (map.isEmpty()) {
            resources.remove();
        }
        return value;
    }
}
