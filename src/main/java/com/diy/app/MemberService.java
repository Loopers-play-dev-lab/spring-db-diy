package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;

@Component
public class MemberService {

	private final PlatformTransactionManager transactionManager;
	private final MemberRepository memberRepository;

	public MemberService(final PlatformTransactionManager transactionManager, final MemberRepository memberRepository) {
		this.transactionManager = transactionManager;
		this.memberRepository = memberRepository;
	}

	public void transfer(final String fromId, final String toId, final int money) {
		final TransactionStatus status = transactionManager.getTransaction();
		try {
			final Member from = memberRepository.findById(fromId).orElseThrow();
			final Member to = memberRepository.findById(toId).orElseThrow();

			memberRepository.update(new Member(fromId, from.getMoney() - money));
			if (toId.equals("ex")) {
				throw new IllegalStateException("이체 중 예외가 발생했습니다. memberId=" + toId);
			}
			memberRepository.update(new Member(toId, to.getMoney() + money));
		} catch (Throwable e) {
			transactionManager.rollback(status);
			throw e;
		}
		transactionManager.commit(status);
	}
}
