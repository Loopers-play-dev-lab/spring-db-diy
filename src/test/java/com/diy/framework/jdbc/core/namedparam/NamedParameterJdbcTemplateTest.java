package com.diy.framework.jdbc.core.namedparam;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import com.diy.framework.jdbc.core.RowMapper;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class NamedParameterJdbcTemplateTest {

	private static final String URL = "jdbc:h2:mem:namedparameterjdbctemplate;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";

	private static final String INSERT_ITEM_SQL = "insert into item(id, name, memo) values (:id, :name, :memo)";
	private static final String SELECT_NAME_BY_ID_RANGE_SQL =
		"select name from item where id >= :minId and id <= :maxId order by id";
	private static final String SELECT_ALL_ITEMS_SQL = "select id, name, memo from item order by id";

	private static final RowMapper<String> NAME_ROW_MAPPER = rs -> rs.getString("name");
	private static final RowMapper<String> MEMO_ROW_MAPPER = rs -> rs.getString("memo");

	private final DataSource dataSource = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
	private final NamedParameterJdbcTemplate namedParameterJdbcTemplate = new NamedParameterJdbcTemplate(dataSource);

	@BeforeEach
	void setUp() throws SQLException {
		try (Connection con = dataSource.getConnection(); Statement stmt = con.createStatement()) {
			stmt.execute("drop table if exists item");
			stmt.execute(
				"create table item (id int not null, name varchar(20) not null, memo varchar(20), primary key (id))");
		}
	}

	@Nested
	@DisplayName("NamedParameterJdbcTemplate - update(String, Map)")
	class Update {

		@Test
		@DisplayName("이름으로 값을 넘겨 행을 추가하는 경우 영향받은 행 수 1이 반환되고 추가한 행이 조회된다")
		void insertTest() {
			final int count = namedParameterJdbcTemplate.update(
				INSERT_ITEM_SQL, Map.of("id", 1, "name", "apple", "memo", "red"));

			assertThat(count).isEqualTo(1);
			assertThat(namedParameterJdbcTemplate.query(SELECT_ALL_ITEMS_SQL, Map.of(), NAME_ROW_MAPPER))
				.containsExactly("apple");
			assertThat(namedParameterJdbcTemplate.query(SELECT_ALL_ITEMS_SQL, Map.of(), MEMO_ROW_MAPPER))
				.containsExactly("red");
		}

		@Test
		@DisplayName("SQL에 있는 이름이 paramMap에 없는 경우 그 이름을 담은 IllegalArgumentException 예외가 발생하고 쿼리는 실행되지 않는다")
		void missingNameTest() {
			final AtomicInteger connectionCount = new AtomicInteger();
			final DataSource countingDataSource = () -> {
				connectionCount.incrementAndGet();
				return dataSource.getConnection();
			};
			final NamedParameterJdbcTemplate countingTemplate = new NamedParameterJdbcTemplate(countingDataSource);

			assertThatThrownBy(() -> countingTemplate.update(INSERT_ITEM_SQL, Map.of("id", 1, "name", "apple")))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("memo");

			assertThat(connectionCount).hasValue(0);
		}
	}

	@Nested
	@DisplayName("NamedParameterJdbcTemplate - query(String, Map, RowMapper)")
	class Query {

		@Test
		@DisplayName("이름으로 조건 값을 넘겨 조회하는 경우 조건에 맞는 행만 매핑한 객체 목록이 반환된다")
		void mapRowsTest() {
			namedParameterJdbcTemplate.update(INSERT_ITEM_SQL, Map.of("id", 1, "name", "apple", "memo", "red"));
			namedParameterJdbcTemplate.update(INSERT_ITEM_SQL, Map.of("id", 2, "name", "banana", "memo", "yellow"));
			namedParameterJdbcTemplate.update(INSERT_ITEM_SQL, Map.of("id", 3, "name", "cherry", "memo", "red"));
			namedParameterJdbcTemplate.update(INSERT_ITEM_SQL, Map.of("id", 4, "name", "durian", "memo", "green"));

			final List<String> names = namedParameterJdbcTemplate.query(
				SELECT_NAME_BY_ID_RANGE_SQL, Map.of("maxId", 3, "minId", 2), NAME_ROW_MAPPER);

			assertThat(names).containsExactly("banana", "cherry");
		}
	}

	@Nested
	@DisplayName("NamedParameterJdbcTemplate - queryForObject(String, Map, RowMapper)")
	class QueryForObject {

		@Test
		@DisplayName("조건에 맞는 행이 1개인 경우 그 행을 매핑한 객체가 반환된다")
		void singleRowTest() {
			namedParameterJdbcTemplate.update(INSERT_ITEM_SQL, Map.of("id", 1, "name", "apple", "memo", "red"));
			namedParameterJdbcTemplate.update(INSERT_ITEM_SQL, Map.of("id", 2, "name", "banana", "memo", "yellow"));

			final String name = namedParameterJdbcTemplate.queryForObject(
				SELECT_NAME_BY_ID_RANGE_SQL, Map.of("minId", 2, "maxId", 2), NAME_ROW_MAPPER);

			assertThat(name).isEqualTo("banana");
		}
	}
}
