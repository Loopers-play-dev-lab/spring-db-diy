package com.diy.app;

import com.diy.framework.jdbc.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;

public class MemberRowMapper implements RowMapper<Member> {

    @Override
    public Member mapRow(final ResultSet rs) throws SQLException {
        final String memberId = rs.getString("member_id");
        final int money = rs.getInt("money");

        return new Member(memberId, money);
    }
}
