package com.diy.app.service;

import com.diy.app.domain.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.jdbc.datasource.DataSource;
import lombok.RequiredArgsConstructor;

import java.sql.Connection;
import java.sql.SQLException;

@RequiredArgsConstructor
public class MemberService {

    private final DataSource dataSource;
    private final MemberRepository memberRepository;

    public void transfer(String fromId, String toId, int money) {
        try (Connection con = dataSource.getConnection()) {
            con.setAutoCommit(false);

            try {
                bizLogic(con, fromId, toId, money);
                con.commit();
            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new DataAccessException("계좌 이체 중 오류가 발생했습니다.", e);
        }
    }

    private void bizLogic(Connection con, String fromId, String toId, int money) {
        final Member fromMember = memberRepository.findByMemberId(con, fromId);
        final Member toMember = memberRepository.findByMemberId(con, toId);

        memberRepository.update(con, fromMember.getMemberId(), fromMember.getMoney() - money);
        if ("ex".equals(toMember.getMemberId())) {
            throw new IllegalStateException("이체 중 예외가 발생했습니다.");
        }
        memberRepository.update(con, toMember.getMemberId(), toMember.getMoney() + money);
    }
}
