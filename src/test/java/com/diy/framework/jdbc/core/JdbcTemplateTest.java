package com.diy.framework.jdbc.core;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.diy.framework.dao.IncorrectResultSizeDataAccessException;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DiyConnectionPool;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class JdbcTemplateTest {

	private static final String URL = "jdbc:h2:mem:jdbctemplate;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";
	private static final long TIMEOUT_MILLIS = 500;

	private static final String INSERT_ITEM_SQL = "insert into item(id, name) values (?, ?)";
	private static final String SELECT_ALL_ITEMS_SQL = "select id, name from item order by id";
	private static final String SELECT_NAME_BY_ID_RANGE_SQL =
		"select name from item where id >= ? and id <= ? order by id";

	private static final RowMapper<String> NAME_ROW_MAPPER = rs -> rs.getString("name");

	private final DataSource dataSource = new DriverManagerDataSource(URL, USERNAME, PASSWORD);
	private final JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

	@BeforeEach
	void setUp() throws SQLException {
		try (Connection con = dataSource.getConnection(); Statement stmt = con.createStatement()) {
			stmt.execute("drop table if exists item");
			stmt.execute("create table item (id int not null, name varchar(20) not null, primary key (id))");
		}
	}

	@Nested
	@DisplayName("JdbcTemplate - update(String, Object...)")
	class UpdateWithArgs {

		@Test
		@DisplayName("args를 넘겨 행을 추가하는 경우 영향받은 행 수 1이 반환되고 추가한 행이 조회된다")
		void insertTest() {
			final int count = jdbcTemplate.update(INSERT_ITEM_SQL, 1, "apple");

			assertThat(count).isEqualTo(1);
			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, NAME_ROW_MAPPER)).containsExactly("apple");
		}

		@Test
		@DisplayName("자동 커밋을 끈 커넥션으로 실행하는 경우 실행 뒤 커밋되어 다른 커넥션에서 조회된다")
		void commitTest() {
			final DataSource manualCommitDataSource = () -> {
				final Connection con = dataSource.getConnection();
				con.setAutoCommit(false);
				return con;
			};

			new JdbcTemplate(manualCommitDataSource).update(INSERT_ITEM_SQL, 1, "apple");

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, NAME_ROW_MAPPER)).containsExactly("apple");
		}

		@Test
		@DisplayName("실행에 성공하는 경우 PreparedStatement가 닫히고 커넥션이 풀에 반납된다")
		void releaseResourcesTest() throws SQLException {
			final List<PreparedStatement> statements = new ArrayList<>();
			final DataSource connectionPool = new DiyConnectionPool(dataSource, 1, TIMEOUT_MILLIS);
			final DataSource recordingDataSource = () -> {
				final Connection con = connectionPool.getConnection();
				return (Connection) Proxy.newProxyInstance(
					Connection.class.getClassLoader(),
					new Class<?>[] {Connection.class},
					(proxy, method, args) -> {
						try {
							final Object result = method.invoke(con, args);
							if (result instanceof PreparedStatement pstmt) {
								statements.add(pstmt);
							}
							return result;
						} catch (InvocationTargetException e) {
							throw e.getCause();
						}
					});
			};
			final JdbcTemplate pooledJdbcTemplate = new JdbcTemplate(recordingDataSource);

			pooledJdbcTemplate.update(INSERT_ITEM_SQL, 1, "apple");

			assertThat(statements).hasSize(1);
			assertThat(statements.get(0).isClosed()).isTrue();
			assertThat(pooledJdbcTemplate.update(INSERT_ITEM_SQL, 2, "banana")).isEqualTo(1);
		}
	}

	@Nested
	@DisplayName("JdbcTemplate - query(String, RowMapper, Object...)")
	class QueryWithArgs {

		@Test
		@DisplayName("args를 넘겨 조회하는 경우 넘긴 순서대로 SQL의 ? 자리에 채워져 조건에 맞는 행만 매핑한 객체 목록이 반환된다")
		void mapRowsTest() {
			jdbcTemplate.update(INSERT_ITEM_SQL, 1, "apple");
			jdbcTemplate.update(INSERT_ITEM_SQL, 2, "banana");
			jdbcTemplate.update(INSERT_ITEM_SQL, 3, "cherry");
			jdbcTemplate.update(INSERT_ITEM_SQL, 4, "durian");

			final List<String> names = jdbcTemplate.query(SELECT_NAME_BY_ID_RANGE_SQL, NAME_ROW_MAPPER, 2, 3);

			assertThat(names).containsExactly("banana", "cherry");
		}
	}

	@Nested
	@DisplayName("JdbcTemplate - queryForObject(String, RowMapper, Object...)")
	class QueryForObject {

		@Test
		@DisplayName("조건에 맞는 행이 1개인 경우 그 행을 매핑한 객체가 반환된다")
		void singleRowTest() {
			jdbcTemplate.update(INSERT_ITEM_SQL, 1, "apple");
			jdbcTemplate.update(INSERT_ITEM_SQL, 2, "banana");

			final String name = jdbcTemplate.queryForObject(SELECT_NAME_BY_ID_RANGE_SQL, NAME_ROW_MAPPER, 2, 2);

			assertThat(name).isEqualTo("banana");
		}

		@Test
		@DisplayName("조건에 맞는 행이 없는 경우 IncorrectResultSizeDataAccessException 예외가 발생한다")
		void noRowTest() {
			jdbcTemplate.update(INSERT_ITEM_SQL, 1, "apple");

			assertThatThrownBy(() -> jdbcTemplate.queryForObject(SELECT_NAME_BY_ID_RANGE_SQL, NAME_ROW_MAPPER, 2, 2))
				.isInstanceOf(IncorrectResultSizeDataAccessException.class);
		}
	}
}
