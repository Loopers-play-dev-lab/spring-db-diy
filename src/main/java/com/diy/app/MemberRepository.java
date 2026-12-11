package com.diy.app;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

public class MemberRepository {

    public void save(final Connection con, final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")";

        con.createStatement().execute(sql);
        con.commit();
        con.close();
    }

    public Member findById(final Connection con, final String memberId) throws SQLException {
        final String sql = "select * from member where member_id = \'" + memberId + "\'";

        final ResultSet resultSet = con.createStatement().executeQuery(sql);

        if (resultSet.next()) {
            final String rsMemberId = resultSet.getString("member_id");
            final int rsMoney = resultSet.getInt("money");

            resultSet.close();
            con.commit();
            con.close();

            return new Member(rsMemberId, rsMoney);
        }

        con.commit();
        con.close();
        return null;
    }

    public void update(final Connection con, final Member member) throws SQLException {
        final String sql = "update member set money = " + member.getMoney() + " where member_id = \'" + member.getMemberId() + "\'";
        con.createStatement().executeUpdate(sql);
        con.commit();
        con.close();
    }

    public void delete(final Connection con, final String memberId) throws SQLException {
        final String sql = "delete from member where member_id = \'" + memberId + "\'";
        con.createStatement().executeUpdate(sql);
        con.commit();
        con.close();
    }
}
