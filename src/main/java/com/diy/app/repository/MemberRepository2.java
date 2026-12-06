package com.diy.app.repository;

import com.diy.app.Member;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.NoSuchElementException;

/**
 * PreparedStatement 사용
 * 객체를 만들 때 sql을 ?가 들어간 틀로 넘기고, 값은 나중에 채움
 * 파라미터는 set~~~ 으로 바인딩
 */
@Slf4j
public class MemberRepository2 {

    public Member save(final Connection con, final Member member) throws SQLException {
        final String sql = "insert into member (member_id, money) values (?, ?)";

        PreparedStatement pstmt = null;

        try {
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, member.getMemberId());
            pstmt.setInt(2, member.getMoney());
            pstmt.executeUpdate();
            return member;
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (pstmt != null) pstmt.close();
            con.close();
        }
    }

    public Member findByMemberId(final Connection con, final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";

        PreparedStatement pstmt = null;
        ResultSet rs = null;

        try {
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, memberId);
            rs = pstmt.executeQuery();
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
            if (pstmt != null) pstmt.close();
            con.close();
        }
    }

    public void update(final Connection con, final String memberId, final int money) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";

        PreparedStatement pstmt = null;

        try {
            pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, money);
            pstmt.setString(2, memberId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (pstmt != null) pstmt.close();
            con.close();
        }
    }

    public void delete(final Connection con, final String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";

        PreparedStatement pstmt = null;

        try {
            pstmt = con.prepareStatement(sql);
            pstmt.setString(1, memberId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        } finally {
            if (pstmt != null) pstmt.close();
            con.close();
        }
    }

}
