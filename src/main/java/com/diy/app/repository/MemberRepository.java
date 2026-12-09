package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JDBCContext;
import com.diy.framework.jdbc.core.JDBCStatement;

import java.sql.SQLException;

/**
 * 순수 JDBC을 이용한 데이터 control
 */
@Component
public class MemberRepository {

    private final JDBCContext jdbcContext;

    public MemberRepository(JDBCContext context) {
        this.jdbcContext = context;
    }

    public int save(final Member member) throws SQLException, InterruptedException {
        final String sql = "insert into member(member_id, money) values (?, ?)";

        return jdbcContext.workWithStatementStrategy(
                new JDBCStatement(
                        sql,
                        member.getMemberId(),
                        member.getMoney()
                )
        );
    }

    public Member findById(final String memberId) throws SQLException, InterruptedException {
        final String sql = "select * from member where member_id = ?";

        return jdbcContext.query(new JDBCStatement(sql, memberId),
                resultSet -> new Member(
                        resultSet.getString("member_id"),
                        resultSet.getInt("money")
                ));
    }

    public int update(final Member member) throws SQLException, InterruptedException {
        final String sql = "update member set member_id = ?, money = ? where member_id = ?";

        return jdbcContext.workWithStatementStrategy(
                new JDBCStatement(
                        sql,
                        member.getMemberId(),
                        member.getMoney(),
                        member.getMemberId()
                )
        );
    }

    public int delete(final Member member) throws SQLException, InterruptedException {
        final String sql = "delete from member where member_id = ?";

        return jdbcContext.workWithStatementStrategy(
                new JDBCStatement(
                        sql,
                        member.getMemberId()
                )
        );
    }
}
