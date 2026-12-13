package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.PrepareStatementSetter;
import com.diy.framework.jdbc.datasource.RowMapper;
import org.h2.command.query.Select;

import javax.annotation.Nullable;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.NoSuchElementException;

@Component
public class MemberRepository {

    private final DataSource dataSource;

    public MemberRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member) throws SQLException {
        PrepareStatementSetter pss = ps -> {
            ps.setString(1, member.getMemberId());
            ps.setInt(2, member.getMoney());
        };

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {
            @Override
            void setParameter(PreparedStatement ps) throws SQLException {

            }

            @Override
            Object mapRow(ResultSet rs) throws SQLException {
                return null;
            }
        };

        jdbcTemplate.executeUpdate("insert into member(member_id, money) values (?, ?)", pss);
    }

    public Member findById(final String memberId) throws SQLException {
        PrepareStatementSetter pss = ps -> {
            ps.setString(1, memberId);
        };

        RowMapper rowMapper = (RowMapper<Member>) rs -> {
            if (rs.next()) {
                return new Member(rs.getString("member_id"), rs.getInt("money"));
            }
            return null;
        };

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {
            @Override
            void setParameter(PreparedStatement ps) throws SQLException {

            }

            @Override
            Member mapRow(ResultSet rs) throws SQLException {
                return null;
            }
        };

        return (Member) jdbcTemplate.findById("select member_id, money from member where member_id = ?", pss, rowMapper);
    }

    public void update(final Member member) throws SQLException {
        PrepareStatementSetter pss = ps -> {
            ps.setInt(1, member.getMoney());
            ps.setString(2, member.getMemberId());
        };

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {

            @Override
            void setParameter(PreparedStatement ps) throws SQLException {

            }

            @Override
            Object mapRow(ResultSet rs) throws SQLException {
                return null;
            }
        };

        jdbcTemplate.executeUpdate("update member set money = ? where member_id = ?", pss);
    }

    public void delete(final String memberId) throws SQLException {
        PrepareStatementSetter pss = ps -> {
            ps.setString(1, memberId);
        };

        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource) {

            @Override
            void setParameter(PreparedStatement ps) throws SQLException {
            }

            @Override
            Object mapRow(ResultSet rs) throws SQLException {
                return null;
            }
        };

        jdbcTemplate.executeUpdate("delete from member where member_id = ?", pss);
    }
}
