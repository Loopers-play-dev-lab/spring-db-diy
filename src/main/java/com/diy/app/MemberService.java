package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;

@Component
public class MemberService {

    private final MemberRepository memberRepository;
    private final DataSource dataSource;

    public MemberService(MemberRepository memberRepository, DataSource dataSource) {
        this.memberRepository = memberRepository;
        this.dataSource = dataSource;
    }

    public void transfer(final String fromId, final String toId, final int money) throws Exception {
        final Connection connection = dataSource.getConnection();
        connection.setAutoCommit(false);

        final Member from = memberRepository.findById(fromId)
                .orElseThrow(() -> new IllegalArgumentException("회원이 없습니다. memberId=" + fromId));
        final Member to = memberRepository.findById(toId)
                .orElseThrow(() -> new IllegalArgumentException("회원이 없습니다. memberId=" + toId));

        memberRepository.update(from.getMoney() - money, fromId);
        if (to.getMemberId().equals("ex")) {
            throw new IllegalStateException("이체중 예외 발생");
        }
        memberRepository.update(to.getMoney() + money, toId);

        connection.commit();
    }
}
