package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.template.ConnectionHolder;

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

    public void transfer(final String fromId, final String toId, final int money) throws SQLException, IllegalAccessException {
        final Connection connection = dataSource.getConnection();
        ConnectionHolder.setConnection(connection);
        connection.setAutoCommit(false);

        try {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(fromId, from.getMoney() - money);
            if (fromId.equals("ex") || toId.equals("ex")) throw new IllegalAccessException("Error ex");
            memberRepository.update(toId, to.getMoney() + money);
            connection.commit();
        } catch (Exception e) {
            connection.rollback();
            throw e;
        } finally {
            connection.setAutoCommit(true);
            ConnectionHolder.clearConnection();
            connection.close();
        }

    }
}
