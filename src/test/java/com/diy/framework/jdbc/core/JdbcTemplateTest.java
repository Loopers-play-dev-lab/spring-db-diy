package com.diy.framework.jdbc.core;

import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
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

        int affectRow = jdbcTemplate.update(con -> {
            PreparedStatement pstmt = con.prepareStatement("update member set money = ? where member_id = ?");
            pstmt.setInt(1, 50000);
            pstmt.setString(2, "memberA");
            return pstmt;
        });

        assertThat(affectRow).isEqualTo(1);
    }

    @Test
    @DisplayName("queryForObject은 결과가 1건이면 그 값을 반환한다")
    void queryForObjectReturnsSingleRow() throws SQLException {
        insertMember("memberA", 10000);

        String result = jdbcTemplate.queryForObject(findByMemberId("memberA"), memberIdMapper);

        assertThat(result).isEqualTo("memberA");
    }

    @Test
    @DisplayName("queryForObject은 결과가 0건이면 NoSuchElementException을 던진다")
    void queryForObjectThrowsExceptionWhenNoRows() {
        assertThatThrownBy(() -> jdbcTemplate.queryForObject(findByMemberId("memberA"), memberIdMapper))
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    @DisplayName("queryForObject은 결과가 2건 이상이면 IllegalStateException을 던진다")
    void queryForObjectThrowsExceptionWhenMultipleRow() throws SQLException {
        insertMember("memberA", 10000);
        insertMember("memberB", 10000);

        assertThatThrownBy(() -> jdbcTemplate.queryForObject(findByAllOrderByMemberId(), memberIdMapper))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("query는 조회 결과를 순서대로 list에 담는다")
    void queryReturnsRowsInOrder() throws SQLException {
        insertMember("memberC", 10000);
        insertMember("memberA", 10000);
        insertMember("memberB", 10000);

        List<String> result = jdbcTemplate.query(findByAllOrderByMemberId(), memberIdMapper);

        assertThat(result).containsExactly("memberA", "memberB", "memberC");
    }

    @Test
    @DisplayName("query는 결과가 0건이면 빈 리스트를 반환한다")
    void queryReturnsEmptyListWhenNoRows() throws SQLException {
        List<String> result = jdbcTemplate.query(findByAllOrderByMemberId(), memberIdMapper);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("자원이 커넥션 풀에 반납된다")
    void resourcesAreReturnedToPool() throws SQLException {
        ConnectionPool cp = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, 1);
        JdbcTemplate cpTemplate = new JdbcTemplate(cp);

        for (int i = 0; i < 10; i++) {
            cpTemplate.query(
                    con -> con.prepareStatement("select * from member"),
                        (rs, rowNum) -> rs.getString("member_id")
            );
        }
    }

    private void insertMember(String memberId, int money) throws SQLException {
        jdbcTemplate.update(con -> {
            PreparedStatement pstmt = con.prepareStatement("insert into member values(?,?)");
            pstmt.setString(1, memberId);
            pstmt.setInt(2, money);
            return pstmt;
        });
    }

    private PreparedStatementCreator findByMemberId(String memberId) throws SQLException {
        return con -> {
            PreparedStatement pstmt = con.prepareStatement("select * from member where member_id = ?");
            pstmt.setString(1, memberId);
            return pstmt;
        };
    }

    private PreparedStatementCreator findByAllOrderByMemberId() throws SQLException {
        return con -> con.prepareStatement("select * from member order by member_id asc");
    }

}