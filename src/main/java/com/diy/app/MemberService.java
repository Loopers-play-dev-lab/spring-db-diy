package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.annotation.Transactional;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final PointService pointService;

    public MemberService(final MemberRepository memberRepository, final PointService pointService) {
        this.memberRepository = memberRepository;
        this.pointService = pointService;
    }

    @Transactional
    public void join(final String memberId) {
        memberRepository.save(new Member(memberId, 0));
        pointService.grant(memberId, 100);
    }

    @Transactional
    public void join(final String memberId, final String recommenderId) {
        memberRepository.save(new Member(memberId, 0));
        pointService.grant(memberId, 100);
        try {
            pointService.grantToRecommender(recommenderId, 100);
        } catch (Exception e) {
            // 추천인 포인트 지급 실패는 무시하고 가입은 진행한다
        }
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
