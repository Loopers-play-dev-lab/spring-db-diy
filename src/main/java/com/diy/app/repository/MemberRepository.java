package com.diy.app.repository;

import com.diy.app.Member;

import java.sql.Connection;
import java.sql.SQLException;

public class MemberRepository {


    public void save(final Connection con, final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")";

        con.createStatement().execute(sql);
        con.commit();
        //con.close();
    }
}
