package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.transaction.TransactionTemplate;

import java.sql.SQLException;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final TransactionTemplate transactionTemplate;

    public MemberService(MemberRepository memberRepository, TransactionTemplate transactionTemplate) {
        this.memberRepository = memberRepository;
        this.transactionTemplate = transactionTemplate;
    }

    public void transfer(final String fromId, final String toId, final int money) throws SQLException {
        transactionTemplate.executeWithoutResult(() -> {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);
            memberRepository.update(fromId, from.getMoney() - money);
            if (fromId.equals("ex") || toId.equals("ex")) throw new IllegalStateException("Error ex");
            memberRepository.update(toId, to.getMoney() + money);
        });
    }
}
