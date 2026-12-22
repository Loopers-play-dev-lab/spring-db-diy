package com.diy.app;

import java.sql.SQLException;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionDefinition;
import com.diy.framework.transaction.TransactionStatus;

@Component
public class MemberService {
	private final PlatformTransactionManager ptm;
	private final MemberRepository memberRepository;

	public MemberService(final PlatformTransactionManager ptm, final MemberRepository memberRepository) {
		this.ptm = ptm;
		this.memberRepository = memberRepository;
	}

	public void transfer(String fromId, String toId, int money) throws SQLException {
		TransactionStatus status = ptm.getTransaction(new TransactionDefinition());
		try {
			final Member from = this.memberRepository.findById(fromId);
			final Member to = this.memberRepository.findById(toId);

			memberRepository.update(new Member(fromId, from.getMoney() - money));
			if (toId.equals("ex")) {
				throw new IllegalStateException("이체 중 예외 발생");
			}
			memberRepository.update(new Member(toId, to.getMoney() + money));

			ptm.commit(status);
		} catch (Exception e) {
			ptm.rollback(status);
			throw e;
		}
	}
}
