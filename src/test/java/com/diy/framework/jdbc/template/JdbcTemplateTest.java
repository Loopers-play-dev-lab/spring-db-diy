package com.diy.framework.jdbc.template;

import com.diy.app.Member;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.PreparedStatement;
import java.sql.SQLException;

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
        jdbcTemplate.execute((PreparedStatementCreator) con -> {
            String runScript = "RUNSCRIPT FROM 'classpath:schema.sql'";
            return con.prepareStatement(runScript);
        });

        int result = jdbcTemplate.update(con -> {
                    String sql = "INSERT INTO member(member_id, money) VALUES(?, ?)";
                    PreparedStatement preparedStatement = con.prepareStatement(sql);
                    preparedStatement.setString(1, "memberTest");
                    preparedStatement.setInt(2, 5000);
                    return preparedStatement;
                }
        );

        Assertions.assertEquals(1, result);

        Member member = jdbcTemplate.query(con -> {
                    String sql = "SELECT * FROM member WHERE member_id = ?";
                    PreparedStatement preparedStatement = con.prepareStatement(sql);
                    preparedStatement.setString(1, "memberTest");
                    return preparedStatement;
                },
                resultSet -> {
                    try {
                        if (resultSet.next()) {
                            Member member1 = new Member();
                            member1.setMemberId(resultSet.getString("member_id"));
                            member1.setMoney(resultSet.getInt("money"));
                            return member1;
                        }
                        return null;
                    } catch (SQLException e) {
                        e.printStackTrace();
                        return null;
                    }
                });

        Assertions.assertNotNull(member);
        Assertions.assertEquals("memberTest", member.getMemberId());
        Assertions.assertEquals(5000, member.getMoney());
    }
}
