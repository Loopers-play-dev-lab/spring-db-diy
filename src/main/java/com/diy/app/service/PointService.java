package com.diy.app.service;

import com.diy.app.domain.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.tx.annotation.Propagation;
import com.diy.framework.tx.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Component
public class PointService {

    private final MemberRepository memberRepository;

    @Transactional
    public void grant(String memberId, int point) {
        Member member = memberRepository.findByMemberId(memberId);
        memberRepository.update(memberId, member.getMoney() + point);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void grantToRecommender(String recommenderId, int point) {
        Member recommender = memberRepository.findByMemberId(recommenderId);
        memberRepository.update(recommenderId, recommender.getMoney() + point);
    }
}
