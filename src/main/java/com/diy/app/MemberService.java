package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.annotation.Transactional;

@Component
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(final MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public void transfer(final String fromId, final String toId, final int money) {
        final Member from = memberRepository.findById(fromId);
        final Member to = memberRepository.findById(toId);
        memberRepository.update(new Member(fromId, from.getMoney() - money));
        validate(to);
        memberRepository.update(new Member(toId, to.getMoney() + money));
    }

    private void validate(final Member to) {
        if ("ex".equals(to.getMemberId())) {
            throw new IllegalStateException("이체 중 예외 발생");
        }
    }
}
