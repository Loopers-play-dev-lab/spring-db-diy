package com.diy.app;

import java.sql.Connection;
import java.sql.SQLException;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.dao.DataAccessException;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

@Component
public class MemberService {

	private final DataSource dataSource;
	private final MemberRepository memberRepository;

	public MemberService(final DataSource dataSource, final MemberRepository memberRepository) {
		this.dataSource = dataSource;
		this.memberRepository = memberRepository;
	}

	public void transfer(final String fromId, final String toId, final int money) {
		try (Connection connection = dataSource.getConnection()) {
			connection.setAutoCommit(false);
			TransactionSynchronizationManager.bindConnection(connection);
			try {
				final Member from = memberRepository.findById(fromId).orElseThrow();
				final Member to = memberRepository.findById(toId).orElseThrow();

				memberRepository.update(new Member(fromId, from.getMoney() - money));
				if (toId.equals("ex")) {
					throw new IllegalStateException("이체 중 예외가 발생했습니다. memberId=" + toId);
				}
				memberRepository.update(new Member(toId, to.getMoney() + money));

				connection.commit();
			} catch (Throwable e) {
				connection.rollback();
				throw e;
			} finally {
				TransactionSynchronizationManager.unbindConnection();
				connection.setAutoCommit(true);
			}
		} catch (SQLException e) {
			throw new DataAccessException(e);
		}
	}
}
