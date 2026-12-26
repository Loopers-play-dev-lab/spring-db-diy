package com.diy.app.service;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.trasaction.PlatformTransactionManager;
import com.diy.framework.trasaction.TransactionStatus;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final PlatformTransactionManager transactionManager;

    public MemberService(MemberRepository memberRepository, PlatformTransactionManager transactionManager) {
        this.memberRepository = memberRepository;
        this.transactionManager = transactionManager;
    }

    public void transfer(final String fromId, final String toId, final int money) {
        final TransactionStatus status = transactionManager.getTransactionStatus();
        try {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(new Member(fromId, from.getMoney() - money));
            memberRepository.update(new Member(toId, to.getMoney() + money));
        } catch (Exception e) {
            transactionManager.rollback(status);
            throw e;
        }

        // commit이 실패하면 매니저가 이미 정리하므로 rollback을 다시 호출하지 않도록 try 밖에 둔다
        transactionManager.commit(status);
    }

}
