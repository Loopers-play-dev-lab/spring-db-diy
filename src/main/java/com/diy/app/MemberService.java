package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.support.TransactionTemplate;

@Component
public class MemberService {

	private final TransactionTemplate transactionTemplate;
	private final MemberRepository memberRepository;

	public MemberService(final PlatformTransactionManager transactionManager, final MemberRepository memberRepository) {
		this.transactionTemplate = new TransactionTemplate(transactionManager);
		this.memberRepository = memberRepository;
	}

	public void transfer(final String fromId, final String toId, final int money) {
		transactionTemplate.executeWithoutResult(() -> {
			final Member from = memberRepository.findById(fromId).orElseThrow();
			final Member to = memberRepository.findById(toId).orElseThrow();

			memberRepository.update(new Member(fromId, from.getMoney() - money));
			if (toId.equals("ex")) {
				throw new IllegalStateException("이체 중 예외가 발생했습니다. memberId=" + toId);
			}
			memberRepository.update(new Member(toId, to.getMoney() + money));
		});
	}
}
