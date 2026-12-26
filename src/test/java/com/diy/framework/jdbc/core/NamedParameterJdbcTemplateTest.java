package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.jdbc.core.RowMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;
import java.util.Map;

import static com.diy.practice.week1.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class NamedParameterJdbcTemplateTest {

    private record Row(String memberId, int money) {
    }

    private static final RowMapper<Row> ROW_MAPPER =
            rs -> new Row(rs.getString("member_id"), rs.getInt("money"));

    private DataSource dataSource;
    private NamedParameterJdbcTemplate template;

    @BeforeEach
    void setUp() throws Exception {
        dataSource = new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);
        template = new NamedParameterJdbcTemplate(dataSource);

        try (Connection con = dataSource.getConnection();
             Statement st = con.createStatement()) {
            st.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    private void insert(final String memberId, final int money) throws Exception {
        template.update("insert into member(member_id, money) values (:memberId, :money)",
                Map.of("memberId", memberId, "money", money));
    }

    @Test
    @DisplayName("update - 영향받은 행 수를 반환한다")
    void updateReturnsAffectedRows() throws Exception {
        assertThat(template.update("insert into member(member_id, money) values (:memberId, :money)",
                Map.of("memberId", "memberA", "money", 10_000))).isEqualTo(1);

        assertThat(template.update("update member set money = :money where member_id = :memberId",
                Map.of("money", 20_000, "memberId", "memberA"))).isEqualTo(1);

        assertThat(template.update("update member set money = :money where member_id = :memberId",
                Map.of("money", 1, "memberId", "nobody"))).isZero();
    }

    @Test
    @DisplayName("queryForObject - 이름으로 바인딩해 한 건을 조회한다")
    void queryForObject() throws Exception {
        insert("memberA", 10_000);
        insert("memberB", 20_000);

        final Row row = template.queryForObject(
                "select member_id, money from member where member_id = :memberId",
                Map.of("memberId", "memberB"), ROW_MAPPER);

        assertThat(row).isEqualTo(new Row("memberB", 20_000));
    }

    @Test
    @DisplayName("queryForObject - 결과가 없으면 null 을 반환한다")
    void queryForObjectNotFound() throws Exception {
        final Row row = template.queryForObject(
                "select member_id, money from member where member_id = :memberId",
                Map.of("memberId", "nobody"), ROW_MAPPER);

        assertThat(row).isNull();
    }

    @Test
    @DisplayName("queryForObject - 결과가 2건 이상이면 IncorrectResultSizeDataAccessException 이 발생한다")
    void queryForObjectTooManyResults() throws Exception {
        insert("memberA", 10_000);
        insert("memberB", 20_000);

        assertThatThrownBy(() -> template.queryForObject(
                "select member_id, money from member where money >= :money",
                Map.of("money", 0), ROW_MAPPER))
                .isInstanceOfSatisfying(IncorrectResultSizeDataAccessException.class, e -> {
                    assertThat(e.getExpectedSize()).isEqualTo(1);
                    assertThat(e.getActualSize()).isEqualTo(2);
                });
    }

    @Test
    @DisplayName("query - 여러 건을 조회하고, 같은 이름을 여러 번 써도 바인딩된다")
    void queryWithRepeatedParameter() throws Exception {
        insert("memberA", 10_000);
        insert("memberB", 20_000);
        insert("memberC", 30_000);

        final List<Row> rows = template.query(
                "select member_id, money from member where money <= :limit or member_id = :id and money <= :limit order by member_id",
                Map.of("limit", 20_000, "id", "memberC"), ROW_MAPPER);

        assertThat(rows).containsExactly(new Row("memberA", 10_000), new Row("memberB", 20_000));
    }

    @Test
    @DisplayName("파라미터가 하나도 없는 SQL 도 실행된다")
    void queryWithoutParameter() throws Exception {
        insert("memberA", 10_000);

        assertThat(template.query("select member_id, money from member", Map.of(), ROW_MAPPER))
                .containsExactly(new Row("memberA", 10_000));
    }

    @Test
    @DisplayName("Map 에 없는 파라미터가 있으면 SQL 실행 전에 예외가 발생한다")
    void missingParameter() {
        assertThatThrownBy(() -> template.query(
                "select member_id, money from member where member_id = :memberId",
                Map.of(), ROW_MAPPER))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("memberId");
    }
}
