package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.dao.DataAccessException;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceUtils;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;
import java.sql.Connection;
import java.sql.SQLException;

@Component
public class MemberService {
    private final DataSource dataSource;
    private final MemberRepository memberRepository;

    public MemberService(DataSource dataSource, MemberRepository memberRepository) {
        this.dataSource = dataSource;
        this.memberRepository = memberRepository;
    }

    public void transfer(String fromId, String toId, int amount) {
        Connection con = DataSourceUtils.getConnection(dataSource);
        TransactionSynchronizationManager.bindResource(dataSource, con);
        try {
            con.setAutoCommit(false);
            try {
                Member from = memberRepository.findById(fromId).orElseThrow();
                Member to = memberRepository.findById(toId).orElseThrow();
                memberRepository.update(new Member(fromId, from.getMoney() - amount));
                memberRepository.update(new Member(toId, to.getMoney() + amount));
                con.commit();
            } catch (RuntimeException e) {
                con.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new DataAccessException(e);
        } finally {
            TransactionSynchronizationManager.unbindResource(dataSource);
            DataSourceUtils.releaseConnection(con, dataSource);
        }
    }
}
