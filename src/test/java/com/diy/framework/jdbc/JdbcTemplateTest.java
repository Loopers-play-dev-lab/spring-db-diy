package com.diy.framework.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import static com.diy.framework.jdbc.TestConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

class JdbcTemplateTest {

    private static final int POOL_SIZE = 1;
    private static final long TIMEOUT_MILLIS = 100;
    private static final String INSERT = "INSERT INTO book(id, title) VALUES (?, ?)";
    private static final String SELECT_ALL = "SELECT id, title FROM book ORDER BY id";
    private static final String SELECT_BY_ID = "SELECT id, title FROM book WHERE id = ?";

    private final ConnectionPool pool =
            new ConnectionPool(new DriverManagerDataSource(url, username, password), POOL_SIZE, TIMEOUT_MILLIS);
    private final JdbcTemplate jdbcTemplate = new JdbcTemplate(pool);
    private final BookRowMapper bookRowMapper = new BookRowMapper();

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DROP TABLE IF EXISTS book");
        jdbcTemplate.update("CREATE TABLE book (id INT PRIMARY KEY, title VARCHAR(20))");
    }

    @Test
    void updateReturnsAffectedRowCount() {
        jdbcTemplate.update(INSERT, 1, "A");
        jdbcTemplate.update(INSERT, 2, "B");

        int count = jdbcTemplate.update("UPDATE book SET title = ?", "C");

        assertThat(count).isEqualTo(2);
    }

    @Test
    void updateBindsNull() {
        jdbcTemplate.update(INSERT, 1, null);

        Book found = jdbcTemplate.queryForObject(SELECT_BY_ID, bookRowMapper, 1);

        assertThat(found.title()).isNull();
    }

    @Test
    void queryMapsAllRows() {
        jdbcTemplate.update(INSERT, 1, "A");
        jdbcTemplate.update(INSERT, 2, "B");

        List<Book> books = jdbcTemplate.query(SELECT_ALL, bookRowMapper);

        assertThat(books).containsExactly(new Book(1, "A"), new Book(2, "B"));
    }

    @Test
    void queryReturnsEmptyListWhenNoRow() {
        List<Book> books = jdbcTemplate.query(SELECT_ALL, bookRowMapper);

        assertThat(books).isEmpty();
    }

    @Test
    void queryForObjectReturnsSingleRow() {
        jdbcTemplate.update(INSERT, 1, "A");
        jdbcTemplate.update(INSERT, 2, "B");

        Book found = jdbcTemplate.queryForObject(SELECT_BY_ID, bookRowMapper, 2);

        assertThat(found).isEqualTo(new Book(2, "B"));
    }

    @Test
    void queryForObjectFailsWhenNoRow() {
        try {
            jdbcTemplate.queryForObject(SELECT_BY_ID, bookRowMapper, 1);
            fail("exception expected");
        } catch (IncorrectResultSizeDataAccessException e) {
            assertThat(e.getActualSize()).isZero();
        }
    }

    @Test
    void queryForObjectFailsWhenMultipleRows() {
        jdbcTemplate.update(INSERT, 1, "A");
        jdbcTemplate.update(INSERT, 2, "B");

        try {
            jdbcTemplate.queryForObject(SELECT_ALL, bookRowMapper);
            fail("exception expected");
        } catch (IncorrectResultSizeDataAccessException e) {
            assertThat(e.getActualSize()).isEqualTo(2);
        }
    }

    @Test
    void sqlExceptionIsTranslatedAndConnectionIsReturned() {
        try {
            jdbcTemplate.update("INSERT INTO unknown_table VALUES (?)", 1);
            fail("exception expected");
        } catch (DataAccessException e) {
            assertThat(e.getCause()).isInstanceOf(SQLException.class);
        }

        assertThat(pool.availableCount()).isEqualTo(POOL_SIZE);
    }

    @Test
    void connectionIsReturnedWhenBindingFails() {
        try {
            jdbcTemplate.update(INSERT, 1, "A", "extra");
            fail("exception expected");
        } catch (DataAccessException e) {
            assertThat(e.getCause()).isInstanceOf(SQLException.class);
        }

        assertThat(pool.availableCount()).isEqualTo(POOL_SIZE);
    }

    @Test
    void connectionIsReturnedWhenMappingFails() {
        jdbcTemplate.update(INSERT, 1, "A");

        try {
            jdbcTemplate.query(SELECT_ALL, new FailingRowMapper());
            fail("exception expected");
        } catch (IllegalStateException e) {
            assertThat(e).hasMessage("mapping failed");
        }

        assertThat(pool.availableCount()).isEqualTo(POOL_SIZE);
    }

    private record Book(int id, String title) {
    }

    private static class BookRowMapper implements RowMapper<Book> {

        @Override
        public Book mapRow(final ResultSet rs) throws SQLException {
            return new Book(rs.getInt("id"), rs.getString("title"));
        }
    }

    private static class FailingRowMapper implements RowMapper<Book> {

        @Override
        public Book mapRow(final ResultSet rs) {
            throw new IllegalStateException("mapping failed");
        }
    }
}
