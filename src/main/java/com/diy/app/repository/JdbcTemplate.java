package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.jdbc.datasource.DataSource;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class JdbcTemplate {

    private final DataSource dataSource;

    public JdbcTemplate(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member, MemberRepository memberRepository) throws SQLException {
        final String sql = memberRepository.createQuery();

        try (Connection con = dataSource.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            memberRepository.setParameter(member, ps);
            ps.executeUpdate();
        }
    }
}
