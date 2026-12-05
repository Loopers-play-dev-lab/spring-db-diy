package com.diy.app;

import com.diy.framework.jdbc.DataAccessException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class MemberRepository {
    private static final String INSERT_SQL = "insert into member (member_id, money) values (?, ?)";
    private static final String SELECT_BY_ID_SQL = "select member_id, money from member where member_id = ?";
    private static final String UPDATE_SQL = "update member set money = ? where member_id = ?";
    private static final String DELETE_SQL = "delete from member where member_id = ?";

    public Member save(Connection connection, Member member) {
        try (PreparedStatement ps = connection.prepareStatement(INSERT_SQL)) {
            ps.setString(1, member.getMemberId());
            ps.setInt(2, member.getMoney());
            ps.executeUpdate();

            return member;
        } catch (SQLException e) {
            throw new DataAccessException("Failed to save member ID: " + member.getMemberId(), e);
        }
    }

    public Optional<Member> findById(Connection connection, String memberId) {
        try (PreparedStatement ps = connection.prepareStatement(SELECT_BY_ID_SQL)) {
            ps.setString(1, memberId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Member(rs.getString("member_id"), rs.getInt("money")));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to find member ID: " + memberId, e);
        }
    }

    public void update(Connection connection, Member member) {
        try (PreparedStatement ps = connection.prepareStatement(UPDATE_SQL)) {
            ps.setInt(1, member.getMoney());
            ps.setString(2, member.getMemberId());
            if (ps.executeUpdate() == 0) {
                throw new DataAccessException("No member to update with ID: " + member.getMemberId());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Failed to update member ID: " + member.getMemberId(), e);
        }
    }

    public void delete(Connection connection, String memberId) {
        try (PreparedStatement ps = connection.prepareStatement(DELETE_SQL)) {
            ps.setString(1, memberId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Failed to delete member ID: " + memberId, e);
        }
    }
}
