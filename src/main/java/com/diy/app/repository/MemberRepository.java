package com.diy.app.repository;

import com.diy.app.Member;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.NoSuchElementException;

/**
 * Statement 사용
 * 객체를 먼저 만들고, 실행할 때 sql을 문자열로 넘김
 * 파라미터는 문자열 이어 붙임
 * 입력값이 sql 문법의 일부가 될 수 있어서 sql injection 취약
 */
@Slf4j
public class MemberRepository {

    public Member save(final Connection con, final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")";

        Statement stmt = null;

        try {
            stmt = con.createStatement();
            stmt.execute(sql);
            con.commit();
            return member;
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (stmt != null) stmt.close();
            con.close();
        }
    }

    public Member findByMemberId(final Connection con, final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = \'" + memberId + "\'";

        Statement stmt = null;
        ResultSet rs = null;

        try {
            stmt = con.createStatement();
            rs = stmt.executeQuery(sql);
            if (rs.next()) {
                return new Member(memberId, rs.getInt("money"));
            } else {
                throw new NoSuchElementException("no data found for member id " + memberId);
            }
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (rs != null) rs.close();
            if (stmt != null) stmt.close();
            con.close();
        }
    }

    public void update(final Connection con, final String memberId, final int money) throws SQLException {
        final String sql = "update member set money = " + money + " where member_id = \'" + memberId + "\'";

        Statement stmt = null;

        try {
            stmt = con.createStatement();
            stmt.execute(sql);
            con.commit();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (stmt != null) stmt.close();
            con.close();
        }
    }

    public void delete(final Connection con, final String memberId) throws SQLException {
        final String sql = "delete from member where member_id = \'" + memberId + "\'";

        Statement stmt = null;

        try {
            stmt = con.createStatement();
            stmt.execute(sql);
            con.commit();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (stmt != null) stmt.close();
            con.close();
        }
    }

}
