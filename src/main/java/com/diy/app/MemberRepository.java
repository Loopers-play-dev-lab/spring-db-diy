package com.diy.app;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.data.DataSource;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
public class MemberRepository {

    private final DataSource dataSource;

    public MemberRepository(final DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member) throws SQLException {
        final Connection con = dataSource.getConnection();

        final String sql = "insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")";

        con.createStatement().execute(sql);
        con.commit();
        con.close();
    }

    public Member findById(final String memberId) throws SQLException {
        final Connection con = dataSource.getConnection();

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

    public void update(final Member member) throws SQLException {
        final Connection con = dataSource.getConnection();

        final String sql = "update member set money = " + member.getMoney() + " where member_id = \'" + member.getMemberId() + "\'";
        con.createStatement().executeUpdate(sql);
        con.commit();
        con.close();
    }

    public void delete(final String memberId) throws SQLException {
        final Connection con = dataSource.getConnection();

        final String sql = "delete from member where member_id = \'" + memberId + "\'";
        con.createStatement().executeUpdate(sql);
        con.commit();
        con.close();
    }
}
