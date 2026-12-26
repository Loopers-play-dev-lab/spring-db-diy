package com.diy.app.service;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.trasaction.support.TransactionSynchronizationManager;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final DataSource dataSource;

    public MemberService(MemberRepository memberRepository, DataSource dataSource) {
        this.memberRepository = memberRepository;
        this.dataSource = dataSource;
    }

    public void transfer(final String fromId, final String toId, final int money) throws SQLException {
        final Connection connection = dataSource.getConnection();
        connection.setAutoCommit(false);
        TransactionSynchronizationManager.bindResource(dataSource, connection);

        try {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(new Member(fromId, from.getMoney() - money));
            memberRepository.update(new Member(toId, to.getMoney() + money));
            connection.commit();
        } catch (final SQLException e) {
            connection.rollback();
            throw e;
        } finally {
            TransactionSynchronizationManager.unbindResource(dataSource);
            connection.setAutoCommit(true);
            connection.close();
        }
    }

}
