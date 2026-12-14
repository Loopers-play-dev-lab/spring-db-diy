package com.diy.app.repository;

import com.diy.app.domain.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.PreparedStatementCreator;
import com.diy.framework.jdbc.datasource.DataSource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;


@Slf4j
@RequiredArgsConstructor
@Component
public class MemberRepository {

    private final DataSource dataSource;

    public Member save(Member member) throws SQLException {
        final String sql = "insert into member (member_id, money) values (?, ?)";

        PreparedStatementCreator creator = con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1, member.getMemberId());
            pstmt.setInt(2, member.getMoney());
            return pstmt;
        };

        try (Connection con = dataSource.getConnection();
            PreparedStatement pstmt = creator.createPreparedStatement(con)) {
            pstmt.executeUpdate();
            return member;
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        }
    }

    public Member findByMemberId(String memberId) throws SQLException {
        final String sql = "select * from member where member_id = ?";

        PreparedStatementCreator creator = con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1, memberId);
            return pstmt;
        };

        try (Connection con = dataSource.getConnection();
            PreparedStatement pstmt = creator.createPreparedStatement(con);
            ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return new Member(rs.getString("member_id"), rs.getInt("money"));
            } else {
                throw new NoSuchElementException("no data found for member id " + memberId);
            }
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        }
    }

    public void update(String memberId, int money) throws SQLException {
        final String sql = "update member set money = ? where member_id = ?";

        PreparedStatementCreator creator = con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setInt(1, money);
            pstmt.setString(2, memberId);
            return pstmt;
        };

        try (Connection con = dataSource.getConnection();
            PreparedStatement pstmt = creator.createPreparedStatement(con);) {
            pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        }
    }

    public void delete(String memberId) throws SQLException {
        final String sql = "delete from member where member_id = ?";

        PreparedStatementCreator creator = con -> {
            PreparedStatement pstmt = con.prepareStatement(sql);
            pstmt.setString(1, memberId);
            return pstmt;
        };

        try (Connection con = dataSource.getConnection();
            PreparedStatement pstmt = creator.createPreparedStatement(con)) {
            pstmt.executeUpdate();
        } catch (SQLException e) {
            log.error("db error", e);
            throw e;
        }
    }

}
