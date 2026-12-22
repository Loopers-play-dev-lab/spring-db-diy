package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;

@Component
public class MemberService {
    private final PlatformTransactionManager transactionManager;
    private final MemberRepository memberRepository;

    public MemberService(PlatformTransactionManager transactionManager, MemberRepository memberRepository) {
        this.transactionManager = transactionManager;
        this.memberRepository = memberRepository;
    }

    public void transfer(String fromId, String toId, int amount) {
        TransactionStatus status = transactionManager.getTransaction();
        try {
            Member from = memberRepository.findById(fromId).orElseThrow();
            Member to = memberRepository.findById(toId).orElseThrow();
            memberRepository.update(new Member(fromId, from.getMoney() - amount));
            memberRepository.update(new Member(toId, to.getMoney() + amount));
        } catch (RuntimeException | Error e) {
            transactionManager.rollback(status);
            throw e;
        }
        transactionManager.commit(status);
    }
}
