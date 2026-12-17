package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.DataAccessException;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.NoSuchElementException;

import static com.diy.framework.jdbc.TestDbConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JdbcTemplateTest {

    private JdbcTemplate jdbcTemplate;
    private final RowMapper<String> memberIdMapper = ((rs, rowNum) -> rs.getString("member_id"));
    private static final String FIND_BY_MEMBER_ID = "select * from member where member_id = ?";
    private static final String FIND_ALL_ORDER_BY_MEMBER_ID = "select * from member order by member_id asc";

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);
        jdbcTemplate = new JdbcTemplate(dataSource);

        try (Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement()) {
            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    @Test
    @DisplayName("update는 영향받은 행 수를 반환한다")
    void updateReturnsAffectRowCount() throws SQLException {
        insertMember("memberA", 10000);
        insertMember("memberB", 10000);

        String sql = "update member set money = ? where member_id = ?";
        int affectRow = jdbcTemplate.update(sql, 50000, "memberA");

        assertThat(affectRow).isEqualTo(1);
    }

    @Test
    @DisplayName("queryForObject은 결과가 1건이면 그 값을 반환한다")
    void queryForObjectReturnsSingleRow() throws SQLException {
        insertMember("memberA", 10000);

        String result = jdbcTemplate.queryForObject(FIND_BY_MEMBER_ID, memberIdMapper, "memberA");

        assertThat(result).isEqualTo("memberA");
    }

    @Test
    @DisplayName("queryForObject은 결과가 0건이면 NoSuchElementException을 던진다")
    void queryForObjectThrowsExceptionWhenNoRows() {
        assertThatThrownBy(() -> jdbcTemplate.queryForObject(FIND_BY_MEMBER_ID, memberIdMapper, "memberA"))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("queryForObject은 결과가 2건 이상이면 IllegalStateException을 던진다")
    void queryForObjectThrowsExceptionWhenMultipleRow() throws SQLException {
        insertMember("memberA", 10000);
        insertMember("memberB", 10000);

        assertThatThrownBy(() -> jdbcTemplate.queryForObject(FIND_ALL_ORDER_BY_MEMBER_ID, memberIdMapper))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("query는 조회 결과를 순서대로 list에 담는다")
    void queryReturnsRowsInOrder() throws SQLException {
        insertMember("memberC", 10000);
        insertMember("memberA", 10000);
        insertMember("memberB", 10000);

        List<String> result = jdbcTemplate.query(FIND_ALL_ORDER_BY_MEMBER_ID, memberIdMapper);

        assertThat(result).containsExactly("memberA", "memberB", "memberC");
    }

    @Test
    @DisplayName("query는 결과가 0건이면 빈 리스트를 반환한다")
    void queryReturnsEmptyListWhenNoRows() throws SQLException {
        List<String> result = jdbcTemplate.query(FIND_ALL_ORDER_BY_MEMBER_ID, memberIdMapper);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("자원이 커넥션 풀에 반납된다")
    void resourcesAreReturnedToPool() throws SQLException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, 1);
        JdbcTemplate cpTemplate = new JdbcTemplate(cp);
        String sql = "select * from member";

        for (int i = 0; i < 10; i++) {
            cpTemplate.query(sql, memberIdMapper);
        }
    }

    @Test
    @DisplayName("SQL 오류가 나면 DataAccessException으로 바꿔서 던진다")
    void translatesSQLException() {
        String wrongSql = "insert into member (memmmber_id, money) values (?, ?)";

        assertThatThrownBy(() -> jdbcTemplate.update(wrongSql, "memberA", 10000))
                .isInstanceOf(DataAccessException.class)
                .hasCauseInstanceOf(SQLException.class);
    }

    private void insertMember(String memberId, int money) throws SQLException {
        String sql = "insert into member (member_id, money) values (?, ?)";
        jdbcTemplate.update(sql, memberId, money);
    }
}