package com.diy.app;

import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.TransactionTemplate;

@Component
public class MemberService {

    private final TransactionTemplate transactionTemplate;
    private final MemberRepository memberRepository;

    public MemberService(TransactionTemplate transactionTemplate, MemberRepository memberRepository) {
        this.transactionTemplate = transactionTemplate;
        this.memberRepository = memberRepository;
    }

    public void transfer(String fromId, String toId, int money) {
        transactionTemplate.executeWithoutResult(() -> {
            Member from = memberRepository.findById(fromId);
            Member to = memberRepository.findById(toId);
            if (from == null || to == null) {
                throw new IllegalArgumentException("이체할 회원을 찾을 수 없습니다.");
            }
            memberRepository.update(fromId, from.getMoney() - money);
            if ("ex".equals(toId)) {
                throw new IllegalStateException("이체 중 예외가 발생했습니다.");
            }
            memberRepository.update(toId, to.getMoney() + money);
        });
    }
}
