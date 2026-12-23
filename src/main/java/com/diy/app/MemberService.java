package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.DataSource;
import com.diy.framework.data.DataSourceTransactionManager;
import com.diy.framework.data.TransactionTemplate;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final DataSource dataSource;

    private final TransactionTemplate transactionTemplate;

    public MemberService(final MemberRepository memberRepository, final DataSource dataSource) {
        this.memberRepository = memberRepository;
        this.dataSource = dataSource;
        this.transactionTemplate = new TransactionTemplate(new DataSourceTransactionManager());
    }

    public void transfer(
            final String fromId,
            final String toId,
            final int money
    ) {
        transactionTemplate.executeWithoutResult(dataSource, () -> {
            final Member from = memberRepository.findById(fromId);
            final Member to = memberRepository.findById(toId);

            memberRepository.update(new Member(fromId, from.getMoney() - money));
            if (to.getMemberId().equals("ex")) {
                throw new IllegalStateException("이체중 예외 발생");
            }
            memberRepository.update(new Member(toId, to.getMoney() + money));
        });
    }

}
