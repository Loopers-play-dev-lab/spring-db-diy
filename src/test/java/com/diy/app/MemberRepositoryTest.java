package com.diy.app;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;
import com.diy.framework.jdbc.IncorrectResultSizeDataAccessException;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static com.diy.app.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

class MemberRepositoryTest {

    private static final String MEMBER_ID = "memberA";
    private static final int MONEY = 10000;

    private final DataSource dataSource = new DriverManagerDataSource(url, username, password);
    private final MemberRepository repository =
            new MemberRepository(new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource)));

    @BeforeEach
    void setUp() throws SQLException {
        try (Connection conn = dataSource.getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("DROP TABLE IF EXISTS member");
            stmt.executeUpdate("CREATE TABLE member ("
                    + "member_id VARCHAR(20) NOT NULL, "
                    + "money INT NOT NULL, "
                    + "PRIMARY KEY (member_id))");
        }
    }

    @Test
    void save() {
        int count = repository.save(new Member(MEMBER_ID, MONEY));

        assertThat(count).isEqualTo(1);
    }

    @Test
    void findById() {
        repository.save(new Member(MEMBER_ID, MONEY));

        Member found = repository.findById(MEMBER_ID);

        assertThat(found.getMemberId()).isEqualTo(MEMBER_ID);
        assertThat(found.getMoney()).isEqualTo(MONEY);
    }

    @Test
    void update() {
        repository.save(new Member(MEMBER_ID, MONEY));

        int count = repository.update(MEMBER_ID, 20000);

        assertThat(count).isEqualTo(1);
        assertThat(repository.findById(MEMBER_ID).getMoney()).isEqualTo(20000);
    }

    @Test
    void delete() {
        repository.save(new Member(MEMBER_ID, MONEY));

        int count = repository.delete(MEMBER_ID);

        assertThat(count).isEqualTo(1);

        try {
            repository.findById(MEMBER_ID);
            fail("exception expected");
        } catch (IncorrectResultSizeDataAccessException e) {
            assertThat(e.getActualSize()).isZero();
        }
    }
}
