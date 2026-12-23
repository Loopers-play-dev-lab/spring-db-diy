package com.diy.framework.jdbc.template;

import com.diy.app.Member;
import com.diy.app.Order;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import static com.diy.common.ConnectionConst.*;

public class NamedJdbcTemplateTest {
    private NamedJdbcTemplate namedJdbcTemplate;

    @BeforeEach
    public void setUp() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(JDBC_URL_INIT, JDBC_USER_NAME, JDBC_PASSWORD);
        ConnectionPool connectionPool = new ConnectionPool(dataSource, 1, 100);
        JdbcTemplate jdbcTemplate = new JdbcTemplate(connectionPool);
        namedJdbcTemplate = new NamedJdbcTemplate(jdbcTemplate);
    }

    @Test
    @DisplayName("JDBC 네이밍 매핑 템플릿 확인 테스트")
    public void test() throws SQLException {
        String runScript = "RUNSCRIPT FROM 'classpath:schema.sql'";
        namedJdbcTemplate.execute(runScript);

        String insertSql = "INSERT INTO member(member_id, money) VALUES(:memberId, :money)";
        int result = namedJdbcTemplate.update(insertSql, Map.of("memberId", "memberTest", "money", 5000));

        Assertions.assertEquals(1, result);

        String selectSql = "SELECT * FROM member WHERE member_id = :memberId";
        Member member = namedJdbcTemplate.queryForObject(selectSql,
                Map.of("memberId", "memberTest"),
                resultSet -> {
                    Member member1 = new Member();
                    member1.setMemberId(resultSet.getString("member_id"));
                    member1.setMoney(resultSet.getInt("money"));
                    return member1;
                });

        Assertions.assertNotNull(member);
        Assertions.assertEquals("memberTest", member.getMemberId());
        Assertions.assertEquals(5000, member.getMoney());

        result = namedJdbcTemplate.update(insertSql, Map.of("memberId", "memberTest2", "money", 10000));

        Assertions.assertEquals(1, result);

        String selectAllSql = "SELECT * FROM member";
        List<Member> members = namedJdbcTemplate.query(selectAllSql, Map.of(), resultSet -> {
            Member member1 = new Member();
            member1.setMemberId(resultSet.getString("member_id"));
            member1.setMoney(resultSet.getInt("money"));
            return member1;
        });

        Assertions.assertEquals(2, members.size());
    }

    @Test
    @DisplayName("Map에 없는 매핑 테스트")
    public void errorTest() throws SQLException {
        String insertSql = "INSERT INTO member(member_id, money) VALUES(:memberId, :money)";

        SQLException exception = Assertions.assertThrows(
                SQLException.class,
                () -> namedJdbcTemplate.update(insertSql, Map.of("memberId", "memberTest3")));
        Assertions.assertEquals("Bind Parameter money is null", exception.getMessage());
    }

    @Test
    @DisplayName("2개 이상의 매핑 테스트")
    public void errorTest2() throws SQLException {
        String insertSql = "INSERT INTO orders(item, amount, member_id) VALUES(:item, :amount, :item)";

        int result = namedJdbcTemplate.update(insertSql, Map.of("item", "itemTest", "amount", 1000));
        Assertions.assertEquals(1, result);

        String selectSql = "SELECT * FROM orders WHERE item = :item";
        Order order = namedJdbcTemplate.queryForObject(selectSql, Map.of("item", "itemTest"), resultSet -> {
            Order order1 = new Order();
            order1.setItem(resultSet.getString("item"));
            order1.setAmount(resultSet.getInt("amount"));
            order1.setMemberId(resultSet.getString("member_id"));
            return order1;
        });

        Assertions.assertEquals("itemTest", order.getItem());
        Assertions.assertEquals("itemTest", order.getMemberId());
    }

}
