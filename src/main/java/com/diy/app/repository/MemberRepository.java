package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.context.annotation.Component;
import com.diy.framework.jdbc.core.JDBCContext;

import java.sql.SQLException;
import java.util.Map;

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
        return jdbcContext.update(
                "insert into member(member_id, money) values (:memberId, :money)",
                Map.of("memberId", member.getMemberId(), "money", member.getMoney())
        );
    }

    public Member findById(final String memberId) throws SQLException, InterruptedException {
        return jdbcContext.queryForObject(
                "select * from member where member_id = :memberId",
                Map.of("memberId", memberId),
                resultSet -> new Member(
                        resultSet.getString("member_id"),
                        resultSet.getInt("money")
                ));
    }

    public int update(final Member member) throws SQLException, InterruptedException {
        return jdbcContext.update(
                "update member set money = :money where member_id = :memberId",
                Map.of("money", member.getMoney(), "memberId", member.getMemberId())
        );
    }

    public int delete(final Member member) throws SQLException, InterruptedException {
        return jdbcContext.update(
                "delete from member where member_id = :memberId",
                Map.of("memberId", member.getMemberId())
        );
    }
}
