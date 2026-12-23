package com.diy.framework.jdbc;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.diy.framework.jdbc.TestConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

class NamedParameterJdbcTemplateTest {

    private static final String INSERT = "INSERT INTO book(title, author) VALUES (:title, :author)";
    private static final String SELECT_BY_TITLE = "SELECT title, author FROM book WHERE title = :title";

    private final JdbcTemplate jdbcTemplate =
            new JdbcTemplate(new DriverManagerDataSource(url, username, password));
    private final NamedParameterJdbcTemplate namedTemplate = new NamedParameterJdbcTemplate(jdbcTemplate);
    private final BookRowMapper bookRowMapper = new BookRowMapper();

    @BeforeEach
    void setUp() {
        jdbcTemplate.update("DROP TABLE IF EXISTS book");
        jdbcTemplate.update("CREATE TABLE book (title VARCHAR(20), author VARCHAR(20))");
    }

    @Test
    void updateBindsByNameRegardlessOfOrder() {
        int count = namedTemplate.update(INSERT, Map.of("author", "kim", "title", "spring"));

        Book found = namedTemplate.queryForObject(SELECT_BY_TITLE, Map.of("title", "spring"), bookRowMapper);

        assertThat(count).isEqualTo(1);
        assertThat(found).isEqualTo(new Book("spring", "kim"));
    }

    @Test
    void queryBindsSameNameRepeatedly() {
        namedTemplate.update(INSERT, Map.of("title", "kim", "author", "lee"));
        namedTemplate.update(INSERT, Map.of("title", "spring", "author", "kim"));
        namedTemplate.update(INSERT, Map.of("title", "jdbc", "author", "park"));

        List<Book> books = namedTemplate.query(
                "SELECT title, author FROM book WHERE title = :word OR author = :word ORDER BY title",
                Map.of("word", "kim"),
                bookRowMapper);

        assertThat(books).containsExactly(new Book("kim", "lee"), new Book("spring", "kim"));
    }

    @Test
    void updateBindsNull() {
        Map<String, Object> params = new HashMap<>();
        params.put("title", "spring");
        params.put("author", null);

        namedTemplate.update(INSERT, params);

        Book found = namedTemplate.queryForObject(SELECT_BY_TITLE, Map.of("title", "spring"), bookRowMapper);
        assertThat(found.author()).isNull();
    }

    @Test
    void failsWhenParameterIsMissing() {
        try {
            namedTemplate.update(INSERT, Map.of("title", "spring"));
            fail("exception expected");
        } catch (IllegalArgumentException e) {
            assertThat(e).hasMessageContaining("author");
        }

        List<Book> books = jdbcTemplate.query("SELECT title, author FROM book", bookRowMapper);
        assertThat(books).isEmpty();
    }

    private record Book(String title, String author) {
    }

    private static class BookRowMapper implements RowMapper<Book> {

        @Override
        public Book mapRow(final ResultSet rs) throws SQLException {
            return new Book(rs.getString("title"), rs.getString("author"));
        }
    }
}
