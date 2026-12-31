package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionTemplate;

@Component
public class MemberService {
	private final TransactionTemplate txTemplate;
	private final MemberRepository memberRepository;

	public MemberService(final PlatformTransactionManager ptm, final MemberRepository memberRepository) {
		this.txTemplate = new TransactionTemplate(ptm);
		this.memberRepository = memberRepository;
	}

	public void transfer(String fromId, String toId, int money) {
		txTemplate.executeWithoutResult(status ->{
			final Member from = this.memberRepository.findById(fromId);
			final Member to = this.memberRepository.findById(toId);

			memberRepository.update(new Member(fromId, from.getMoney() - money));
			if (toId.equals("ex")) {
				throw new IllegalStateException("이체 중 예외 발생");
			}
			memberRepository.update(new Member(toId, to.getMoney() + money));
		});
	}
}
