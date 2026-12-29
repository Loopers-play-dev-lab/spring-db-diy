package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.annotation.Propagation;
import com.diy.framework.transaction.annotation.Transactional;

@Component
public class PointService {

    private final MemberRepository memberRepository;

    public PointService(final MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public void grant(final String memberId, final int point) {
        final Member member = memberRepository.findById(memberId);
        memberRepository.update(new Member(memberId, member.getMoney() + point));
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void grantToRecommender(final String recommenderId, final int point) {
        final Member recommender = memberRepository.findById(recommenderId);
        memberRepository.update(new Member(recommenderId, recommender.getMoney() + point));
    }
}
