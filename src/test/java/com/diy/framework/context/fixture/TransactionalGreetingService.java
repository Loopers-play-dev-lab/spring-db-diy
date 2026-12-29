package com.diy.framework.context.fixture;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.annotation.Transactional;

@Component
public class TransactionalGreetingService {

    private final GreetingRepository greetingRepository;

    public TransactionalGreetingService(final GreetingRepository greetingRepository) {
        this.greetingRepository = greetingRepository;
    }

    @Transactional
    public String greet() {
        return greetingRepository.find();
    }

    @Transactional
    public String fail() {
        throw new IllegalStateException("실패");
    }

    public String greetWithoutTransaction() {
        return greetingRepository.find();
    }
}
