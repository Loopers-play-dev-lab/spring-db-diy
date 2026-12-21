package com.diy.app;

import java.sql.Connection;
import java.sql.SQLException;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.TransactionSynchronizationManager;

@Component
public class MemberService {
	private final DataSource dataSource;
	private final MemberRepository memberRepository;

	public MemberService(final DataSource dataSource, final MemberRepository memberRepository) {
		this.dataSource = dataSource;
		this.memberRepository = memberRepository;
	}

	public void transfer(String fromId, String toId, int money) throws SQLException {
		Connection conn = null;
		try {
			conn = dataSource.getConnection();
			conn.setAutoCommit(false);
			TransactionSynchronizationManager.bindResource(dataSource, conn);

			final Member from = this.memberRepository.findById(fromId);
			final Member to = this.memberRepository.findById(toId);

			memberRepository.update(new Member(fromId, from.getMoney() - money));
			if (toId.equals("ex")) {
				throw new IllegalStateException("이체 중 예외 발생");
			}
			memberRepository.update(new Member(toId, to.getMoney() + money));

			conn.commit();
		} catch (Exception e) {
			if (conn != null) {
				conn.rollback();
			}
			throw e;
		} finally {
			if (conn != null) {
				TransactionSynchronizationManager.unbindResource(dataSource);
				conn.close();
			}
		}
	}
}
