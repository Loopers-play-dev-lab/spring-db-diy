package com.diy.app.service;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.trasaction.support.TransactionTemplate;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final TransactionTemplate transactionTemplate;

    public MemberService(MemberRepository memberRepository, TransactionTemplate transactionTemplate) {
        this.memberRepository = memberRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public void transfer(final String fromId, final String toId, final int money) {
        transactionTemplate.executeWithoutResult(status -> {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(new Member(fromId, from.getMoney() - money));
            memberRepository.update(new Member(toId, to.getMoney() + money));
        });
    }

}
