package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.support.TransactionTemplate;

@Component
public class MemberService {

    private final TransactionTemplate transactionTemplate;
    private final MemberRepository memberRepository;

    public MemberService(final PlatformTransactionManager transactionManager, final MemberRepository memberRepository) {
        this.transactionTemplate = new TransactionTemplate(transactionManager);
        this.memberRepository = memberRepository;
    }

    public void transfer(final String fromId, final String toId, final int money) {
        transactionTemplate.executeWithoutResult(status -> {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(new Member(fromId, from.getMoney() - money));
            validate(to);
            memberRepository.update(new Member(toId, to.getMoney() + money));
        });
    }

    private void validate(final Member to) {
        if ("ex".equals(to.getMemberId())) {
            throw new IllegalStateException("이체 중 예외 발생");
        }
    }
}
