package com.diy.app.service;

import com.diy.app.domain.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.tx.PlatformTransactionManager;
import com.diy.framework.tx.TransactionStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class MemberService {

    private final PlatformTransactionManager txManager;
    private final MemberRepository memberRepository;

    public void transfer(String fromId, String toId, int money) {
        final TransactionStatus status = txManager.getTransaction();

        try {
            bizLogic(fromId, toId, money);
        } catch (RuntimeException e) {
            txManager.rollback(status);
            throw e;
        }
        txManager.commit(status);
    }

    private void bizLogic(String fromId, String toId, int money) {
        final Member fromMember = memberRepository.findByMemberId(fromId);
        final Member toMember = memberRepository.findByMemberId(toId);

        memberRepository.update(fromMember.getMemberId(), fromMember.getMoney() - money);
        if ("ex".equals(toMember.getMemberId())) {
            throw new IllegalStateException("이체 중 예외가 발생했습니다.");
        }
        memberRepository.update(toMember.getMemberId(), toMember.getMoney() + money);
    }

}
