package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.DataSource;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class MemberService {

    private final DataSource dataSource;
    private final MemberRepository memberRepository;

    public MemberService(final DataSource dataSource, final MemberRepository memberRepository) {
        this.dataSource = dataSource;
        this.memberRepository = memberRepository;
    }

    public void transfer(final String fromId, final String toId, final int money) throws SQLException {
        final Connection connection = dataSource.getConnection();
        connection.setAutoCommit(false);
        TransactionSynchronizationManager.bindResource(dataSource, connection);
        try {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(new Member(fromId, from.getMoney() - money));
            validate(to);
            memberRepository.update(new Member(toId, to.getMoney() + money));
            connection.commit();
        } catch (RuntimeException e) {
            connection.rollback();
            throw e;
        } finally {
            TransactionSynchronizationManager.unbindResource(dataSource);
            connection.setAutoCommit(true);
            connection.close();
        }
    }

    private void validate(final Member to) {
        if ("ex".equals(to.getMemberId())) {
            throw new IllegalStateException("이체 중 예외 발생");
        }
    }
}
