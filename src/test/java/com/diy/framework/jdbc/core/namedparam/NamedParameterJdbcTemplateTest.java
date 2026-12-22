package com.diy.framework.jdbc.core.namedparam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.diy.framework.dao.DataAccessException;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceProperties;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NamedParameterJdbcTemplateTest {
    private NamedParameterJdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() throws SQLException {
        DataSourceProperties props = DataSourceProperties.load("application.properties");
        DataSource dataSource = new DriverManagerDataSource(props.url(), props.username(), props.password());
        jdbcTemplate = new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource));
        try (Connection connection = dataSource.getConnection();
                Statement statement = connection.createStatement()) {
            statement.execute("runscript from 'classpath:/schema.sql'");
        }
    }

    @Test
    void updateThrowsWhenParameterNameIsMissingFromMap() {
        Map<String, Object> misspelled = Map.of("money", 1000, "memberID", "memberA");

        assertThatExceptionOfType(DataAccessException.class)
                .isThrownBy(() ->
                        jdbcTemplate.update("update member set money = :money where member_id = :memberId", misspelled))
                .withMessageContaining("memberId")
                .withNoCause();
    }

    @Test
    void updateBindsSqlNullWhenParameterIsMappedToNull() {
        Map<String, Object> params = new HashMap<>();
        params.put("item", "book");
        params.put("memberId", null);

        jdbcTemplate.update("insert into orders (item, member_id) values (:item, :memberId)", params);

        Integer ordersWithoutMember = jdbcTemplate.queryForObject(
                "select count(*) from orders where item = :item and member_id is null",
                Map.of("item", "book"),
                rs -> rs.getInt(1));
        assertThat(ordersWithoutMember).isEqualTo(1);
    }
}
