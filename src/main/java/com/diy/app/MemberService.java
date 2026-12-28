package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.support.TransactionTemplate;

@Component
public class MemberService {
    private final MemberRepository memberRepository;
    private final TransactionTemplate transactionTemplate;

    public MemberService(MemberRepository memberRepository, TransactionTemplate transactionTemplate) {
        this.memberRepository = memberRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public void transfer(String fromId, String toId, int amount) {
        transactionTemplate.executeWithoutResult(status -> {
            Member from = memberRepository.findById(fromId).orElseThrow();
            Member to = memberRepository.findById(toId).orElseThrow();
            memberRepository.update(new Member(fromId, from.getMoney() - amount));
            memberRepository.update(new Member(toId, to.getMoney() + amount));
        });
    }
}
