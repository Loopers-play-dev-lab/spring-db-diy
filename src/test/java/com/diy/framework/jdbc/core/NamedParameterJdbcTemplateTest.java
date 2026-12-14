package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import static com.diy.framework.jdbc.TestDbConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NamedParameterJdbcTemplateTest {

    private NamedParameterJdbcTemplate jdbcTemplate;
    private final RowMapper<String> memberIdMapper = (rs, rowNum) -> rs.getString("member_id");
    private final RowMapper<Integer> moneyMapper = (rs, rowNum) -> rs.getInt("money");
    private static final String INSERT_MEMBER = "insert into member (member_id, money) values (:memberId, :money)";
    private static final String FIND_MONEY_BY_MEMBER_ID = "select money from member where member_id = :memberId";

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);
        jdbcTemplate = new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource));

        try (Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement()) {
            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    @Test
    @DisplayName("Map에 넣는 순서와 상관없이 이름에 맞는 자리에 값이 바인딩된다")
    void bindByName() throws SQLException {
        insertMember("memberA", 10000);

        String sql = "update member set money = :money where member_id = :memberId";
        jdbcTemplate.update(sql, Map.of("memberId", "memberA", "money", 20000));

        Integer money = jdbcTemplate.queryForObject(FIND_MONEY_BY_MEMBER_ID, Map.of("memberId", "memberA"), moneyMapper);
        assertThat(money).isEqualTo(20000);
    }

    @Test
    @DisplayName("같은 이름이 여러 번 나오면 같은 값이 모든 자리에 바인딩된다")
    void bindSameNameMultipleTimes() throws SQLException {
        insertMember("memberA", 10000);
        insertMember("memberB", 10000);
        insertMember("memberC", 20000);

        String sql = "select * from member where money >= :money and money <= :money";
        List<String> result = jdbcTemplate.query(sql, Map.of("money", 10000), memberIdMapper);

        assertThat(result).containsExactlyInAnyOrder("memberA", "memberB");
    }

    @Test
    @DisplayName("sql의 이름이 Map에 존재하지 않으면 IllegalArgumentException을 던진다")
    void throwsExceptionWhenParameterMissing() {
        assertThatThrownBy(() -> jdbcTemplate.update(INSERT_MEMBER, Map.of("membbberId", "memberA", "money", 10000)))
            .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("파라미터가 없는 sql은 빈 Map으로 조회 가능하다")
    void queryWithoutParameter() throws SQLException {
        insertMember("memberB", 10000);
        insertMember("memberA", 10000);

        String sql = "select * from member order by member_id asc";
        List<String> result = jdbcTemplate.query(sql, Map.of(), memberIdMapper);

        assertThat(result).containsExactly("memberA", "memberB");
    }

    private void insertMember(String memberId, int money) throws SQLException {
        jdbcTemplate.update(INSERT_MEMBER, Map.of("memberId", memberId, "money", money));
    }
}