package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

@Component
public class MemberRepository {

    private final DataSource dataSource;

    public MemberRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member) throws SQLException {
        final String insertSql = "insert into member(member_id, money) values (?, ?)";

        try (final Connection connection = dataSource.getConnection();
            final PreparedStatement statement = connection.prepareStatement(insertSql)) {
            statement.setString(1, member.getMemberId());
            statement.setInt(2, member.getMoney());
            statement.executeUpdate();
        }
    }

    public Optional<Member> findById(final String memberId) throws SQLException {
        final String selectSql = "select member_id, money from member where member_id = ?";

        try (final Connection connection = dataSource.getConnection();
            final PreparedStatement statement = connection.prepareStatement(selectSql)) {
            statement.setString(1, memberId);

            try (final ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) return Optional.empty();
                return Optional.of(new Member(resultSet.getString("member_id"), resultSet.getInt("money")));
            }
        }
    }

    public void update(final Member member) throws SQLException {
        final String updateSql = "update member set money = ? where member_id = ?";

        try (final Connection connection = dataSource.getConnection();
            final PreparedStatement statement = connection.prepareStatement(updateSql)) {
            statement.setInt(1, member.getMoney());
            statement.setString(2, member.getMemberId());
            statement.executeUpdate();
        }
    }

    public void delete(final String memberId) throws SQLException {
        final String deleteSql = "delete from member where member_id = ?";

        try (final Connection connection = dataSource.getConnection();
            final PreparedStatement statement = connection.prepareStatement(deleteSql)) {
            statement.setString(1, memberId);
            statement.executeUpdate();
        }
    }
}
