package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.TransactionTemplate;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final TransactionTemplate transactionTemplate;

    public MemberService(MemberRepository memberRepository, TransactionTemplate transactionTemplate) {
        this.memberRepository = memberRepository;
        this.transactionTemplate = transactionTemplate;
    }


    public void transfer(final String fromId, final String toId, final int money) {
        transactionTemplate.executeWithoutResult(() -> {
            final Member from = memberRepository.findById(fromId).orElseThrow(() -> new IllegalArgumentException("회원이 없습니다. memberId=" + fromId));
            final Member to = memberRepository.findById(toId).orElseThrow(() -> new IllegalArgumentException("회원이 없습니다. memberId=" + toId));

            memberRepository.update(from.getMoney() - money, fromId);
            if (to.getMemberId().equals("ex")) {
                throw new IllegalStateException("이체중 예외 발생");
            }
            memberRepository.update(to.getMoney() + money, toId);
        });
    }
}
