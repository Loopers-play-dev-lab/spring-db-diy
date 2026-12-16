package com.diy.framework.jdbc.template;

import com.diy.app.Member;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;

import static com.diy.common.ConnectionConst.*;

public class JdbcTemplateTest {
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    public void setUp() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(JDBC_URL_INIT, JDBC_USER_NAME, JDBC_PASSWORD);
        ConnectionPool connectionPool = new ConnectionPool(dataSource, 1, 100);
        jdbcTemplate = new JdbcTemplate(connectionPool);
    }

    @Test
    @DisplayName("JDBC 콜백 템플릿 확인 테스트")
    public void test() throws SQLException {
        String runScript = "RUNSCRIPT FROM 'classpath:schema.sql'";
        jdbcTemplate.execute(runScript);

        String insertSql = "INSERT INTO member(member_id, money) VALUES(?, ?)";
        int result = jdbcTemplate.update(insertSql, "memberTest", 5000);

        Assertions.assertEquals(1, result);

        String selectSql = "SELECT * FROM member WHERE member_id = ?";
        Member member = jdbcTemplate.queryForObject(selectSql,
                resultSet -> {
                    Member member1 = new Member();
                    member1.setMemberId(resultSet.getString("member_id"));
                    member1.setMoney(resultSet.getInt("money"));
                    return member1;
                }, "memberTest");

        Assertions.assertNotNull(member);
        Assertions.assertEquals("memberTest", member.getMemberId());
        Assertions.assertEquals(5000, member.getMoney());

        String insertSql2 = "INSERT INTO member(member_id, money) VALUES(?, ?)";
        result = jdbcTemplate.update(insertSql2, "memberTest2", 10000);

        Assertions.assertEquals(1, result);

        String selectAllSql = "SELECT * FROM member";
        List<Member> members = jdbcTemplate.query(selectAllSql, resultSet -> {
            Member member1 = new Member();
            member1.setMemberId(resultSet.getString("member_id"));
            member1.setMoney(resultSet.getInt("money"));
            return member1;
        });

        Assertions.assertEquals(2, members.size());
    }
}
