package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.transaction.TransactionManager;

import java.sql.SQLException;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final TransactionManager transactionManager;

    public MemberService(MemberRepository memberRepository, TransactionManager transactionManager) {
        this.memberRepository = memberRepository;
        this.transactionManager = transactionManager;
    }

    public void transfer(final String fromId, final String toId, final int money) throws SQLException, IllegalAccessException {
        transactionManager.begin();

        try {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(fromId, from.getMoney() - money);
            if (fromId.equals("ex") || toId.equals("ex")) throw new IllegalAccessException("Error ex");
            memberRepository.update(toId, to.getMoney() + money);
            transactionManager.commit();
        } catch (Exception e) {
            transactionManager.rollback();
            throw e;
        } finally {
            transactionManager.close();
        }

    }
}
