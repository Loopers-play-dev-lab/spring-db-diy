package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionStatus;

import java.sql.SQLException;

@Component
public class MemberService {

    private final PlatformTransactionManager transactionManager;
    private final MemberRepository memberRepository;

    public MemberService(PlatformTransactionManager transactionManager, MemberRepository memberRepository) {
        this.transactionManager = transactionManager;
        this.memberRepository = memberRepository;
    }

    public void transfer(String fromId, String toId, int money) throws SQLException {
        TransactionStatus status = transactionManager.getTransaction();
        try {
            bizLogic(fromId, toId, money);
            transactionManager.commit(status);
        } catch (SQLException | RuntimeException e) {
            rollbackQuietly(status, e);
            throw e;
        }
    }

    private void bizLogic(String fromId, String toId, int money) throws SQLException {
        final Member from = findMember(fromId);
        final Member to = findMember(toId);

        memberRepository.update(new Member(fromId, from.getMoney() - money));
        validate(to);
        memberRepository.update(new Member(toId, to.getMoney() + money));
    }

    private Member findMember(String memberId) throws SQLException {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 회원입니다. memberId=" + memberId));
    }

    private void rollbackQuietly(TransactionStatus status, Exception cause) {
        if (status.isCompleted()) {
            return;
        }
        try {
            transactionManager.rollback(status);
        } catch (RuntimeException rollbackEx) {
            cause.addSuppressed(rollbackEx);
        }
    }

    private void validate(Member to) {
        if ("ex".equals(to.getMemberId())) {
            throw new IllegalStateException("이체 중 예외 발생");
        }
    }
}
