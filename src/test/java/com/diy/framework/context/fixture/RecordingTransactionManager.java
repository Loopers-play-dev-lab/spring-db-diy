package com.diy.framework.context.fixture;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;
import com.diy.framework.transaction.annotation.Propagation;

import java.util.ArrayList;
import java.util.List;

@Component
public class RecordingTransactionManager implements PlatformTransactionManager {

    private final List<String> events = new ArrayList<>();

    @Override
    public TransactionStatus getTransaction(final Propagation propagation) {
        events.add("begin");
        return new TransactionStatus(null, true);
    }

    @Override
    public void commit(final TransactionStatus status) {
        events.add("commit");
    }

    @Override
    public void rollback(final TransactionStatus status) {
        events.add("rollback");
    }

    public List<String> getEvents() {
        return events;
    }
}
