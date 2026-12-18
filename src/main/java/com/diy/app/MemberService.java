package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;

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

    public void transfer(String fromId, String toId, int money) throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);
            try {
                bizLogic(fromId, toId, money);
                conn.commit();
            } catch (SQLException | RuntimeException e) {
                rollbackQuietly(conn, e);
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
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

    private void rollbackQuietly(Connection conn, Exception cause) {
        try {
            conn.rollback();
        } catch (SQLException rollbackEx) {
            cause.addSuppressed(rollbackEx);
        }
    }

    private void validate(Member to) {
        if ("ex".equals(to.getMemberId())) {
            throw new IllegalStateException("이체 중 예외 발생");
        }
    }
}
