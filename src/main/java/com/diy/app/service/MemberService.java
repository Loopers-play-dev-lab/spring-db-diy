package com.diy.app.service;

import com.diy.app.domain.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.tx.TransactionSynchronizationManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.SQLException;

@Slf4j
@RequiredArgsConstructor
public class MemberService {

    private final DataSource dataSource;
    private final MemberRepository memberRepository;

    public void transfer(String fromId, String toId, int money) {
        final Connection con = getConnection();

        try {
            con.setAutoCommit(false);
            TransactionSynchronizationManager.bindResource(dataSource, con);

            bizLogic(fromId, toId, money);
            con.commit();
        } catch (SQLException e) {
            rollback(con, e);
            throw new DataAccessException("계좌 이체 중 오류가 발생했습니다.", e);
        } catch (RuntimeException e) {
            rollback(con, e);
            throw e;
        } finally {
            release(con);
        }
    }

    private void bizLogic(String fromId, String toId, int money) {
        final Member fromMember = memberRepository.findByMemberId(fromId);
        final Member toMember = memberRepository.findByMemberId(toId);

        memberRepository.update(fromMember.getMemberId(), fromMember.getMoney() - money);
        if ("ex".equals(toMember.getMemberId())) {
            throw new IllegalStateException("이체 중 예외가 발생했습니다.");
        }
        memberRepository.update(toMember.getMemberId(), toMember.getMoney() + money);
    }
    
    private Connection getConnection() {
        try {
            return dataSource.getConnection();
        } catch (SQLException e) {
            throw new DataAccessException("커넥션을 얻지 못했습니다.", e);
        }
    }
    
    private void rollback(Connection con, Exception originalException) {
        try {
            con.rollback();
        } catch (SQLException e) {
            originalException.addSuppressed(e);
        }
    }
    
    // 내가 바인딩한 커넥션일 때만 해제
    private void release(Connection con) {
        if (TransactionSynchronizationManager.getResource(dataSource) == con) {
            TransactionSynchronizationManager.unbindResource(dataSource);
        }
        
        try {
            con.close();
        } catch (SQLException e) {
            log.error("커넥션 반납 중 오류가 발생했습니다.", e);
        }
    }

}
