package com.diy.framework.trasaction.support;

import java.util.HashMap;
import java.util.Map;

public class TransactionSynchronizationManager {

    private static final ThreadLocal<Map<Object, Object>> resources = ThreadLocal.withInitial(HashMap::new);

    public static Object getResource(final Object key) {
        return resources.get().get(key);
    }

    public static void bindResource(final Object key, final Object value) {
        if (resources.get().putIfAbsent(key, value) != null) {
            throw new IllegalStateException("이미 바인딩된 리소스가 있습니다. key=" + key);
        }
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
