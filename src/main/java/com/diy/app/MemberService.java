package com.diy.app;

import com.diy.app.repository.MemberRepository;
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
        try (Connection connection = dataSource.getConnection()) {
            connection.setAutoCommit(false);
            try {
                Member from = memberRepository.findById(fromId);
                Member to = memberRepository.findById(toId);
                if (from == null || to == null) {
                    throw new IllegalArgumentException("이체할 회원을 찾을 수 없습니다.");
                }
                memberRepository.update(fromId, from.getMoney() - money);
                if ("ex".equals(toId)) {
                    throw new IllegalStateException("이체 중 예외가 발생했습니다.");
                }
                memberRepository.update(toId, to.getMoney() + money);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }
}
