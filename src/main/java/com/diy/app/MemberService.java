package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.TransactionManager;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final TransactionManager transactionManager;

    public MemberService(MemberRepository memberRepository, TransactionManager transactionManager) {
        this.memberRepository = memberRepository;
        this.transactionManager = transactionManager;
    }


    public void transfer(final String fromId, final String toId, final int money) {
        transactionManager.begin();

        try {
            final Member from = memberRepository.findById(fromId)
                    .orElseThrow(() -> new IllegalArgumentException("회원이 없습니다. memberId=" + fromId));
            final Member to = memberRepository.findById(toId)
                    .orElseThrow(() -> new IllegalArgumentException("회원이 없습니다. memberId=" + toId));

            memberRepository.update(from.getMoney() - money, fromId);
            if (to.getMemberId().equals("ex")) {
                throw new IllegalStateException("이체중 예외 발생");
            }
            memberRepository.update(to.getMoney() + money, toId);

        } catch (RuntimeException e) {
            transactionManager.rollback();
            throw e;
        }

        transactionManager.commit();
    }
}
