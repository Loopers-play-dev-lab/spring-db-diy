package com.diy.app.service;

import com.diy.app.domain.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.tx.TransactionTemplate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Component
public class MemberService {

    private final TransactionTemplate txTemplate;
    private final MemberRepository memberRepository;

    public void transfer(String fromId, String toId, int money) {
        txTemplate.executeWithoutResult(status -> bizLogic(fromId, toId, money));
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
