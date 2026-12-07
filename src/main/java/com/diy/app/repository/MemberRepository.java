package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Autowired;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.connection.ConnectionPool;
import com.diy.framework.jdbc.connection.DataSource;

import java.sql.Connection;
import java.sql.SQLException;

@Component
public class MemberRepository {

    private final DataSource dataSource;

    @Autowired
    public MemberRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void save(final Member member) throws SQLException {
        final String sql = "insert into member(member_id, money) values (\'" + member.getMemberId() + "\', " + member.getMoney() + ")";
        Connection con = dataSource.getConnection();
        con.createStatement().execute(sql);
        con.commit();
        //con.close();
    }
}
