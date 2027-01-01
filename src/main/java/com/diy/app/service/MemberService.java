package com.diy.app.service;

import com.diy.app.domain.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.tx.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final PointService pointService;

    @Transactional
    public void transfer(String fromId, String toId, int money) {
        final Member fromMember = memberRepository.findByMemberId(fromId);
        final Member toMember = memberRepository.findByMemberId(toId);

        memberRepository.update(fromMember.getMemberId(), fromMember.getMoney() - money);
        if ("ex".equals(toMember.getMemberId())) {
            throw new IllegalStateException("이체 중 예외가 발생했습니다.");
        }
        memberRepository.update(toMember.getMemberId(), toMember.getMoney() + money);
    }

    @Transactional
    public void join(String memberId) {
        memberRepository.save(new Member(memberId, 0));
        pointService.grant(memberId, 100);
    }

}
