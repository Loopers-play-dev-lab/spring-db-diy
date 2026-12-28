package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.transaction.PlatformTransactionManager;
import com.diy.framework.data.transaction.TransactionTemplate;

@Component
public class MemberService {

    private final MemberRepository memberRepository;

    private final TransactionTemplate transactionTemplate;

    public MemberService(
            final MemberRepository memberRepository,
            final PlatformTransactionManager manager
    ) {
        this.memberRepository = memberRepository;
        this.transactionTemplate = new TransactionTemplate(manager);
    }

    public void transfer(
            final String fromId,
            final String toId,
            final int money
    ) {
        transactionTemplate.executeWithoutResult(status -> {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);

            memberRepository.update(new Member(fromId, from.getMoney() - money));
            if (to.getMemberId().equals("ex")) {
                throw new IllegalStateException("이체중 예외 발생");
            }
            memberRepository.update(new Member(toId, to.getMoney() + money));
        });
    }

}
