package com.diy.framework.transaction.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceTransactionManager;
import com.diy.framework.jdbc.datasource.DiyConnectionPool;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class TransactionTemplateTest {

	private static final String URL = "jdbc:h2:mem:transactiontemplate;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";
	private static final long TIMEOUT_MILLIS = 500;

	private static final String INSERT_ITEM_SQL = "insert into item(id) values (?)";
	private static final String SELECT_ALL_ITEMS_SQL = "select id from item order by id";

	private static final RowMapper<Integer> ID_ROW_MAPPER = rs -> rs.getInt("id");

	private JdbcTemplate jdbcTemplate;
	private TransactionTemplate transactionTemplate;

	@BeforeEach
	void setUp() throws SQLException {
		final DataSource dataSource =
			new DiyConnectionPool(new DriverManagerDataSource(URL, USERNAME, PASSWORD), 1, TIMEOUT_MILLIS);
		jdbcTemplate = new JdbcTemplate(dataSource);
		transactionTemplate = new TransactionTemplate(new DataSourceTransactionManager(dataSource));

		try (Connection con = dataSource.getConnection(); Statement stmt = con.createStatement()) {
			stmt.execute("drop table if exists item");
			stmt.execute("create table item (id int not null, primary key (id))");
		}
	}

	@AfterEach
	void tearDown() {
		TransactionSynchronizationManager.unbindConnection();
	}

	@Nested
	@DisplayName("TransactionTemplate - execute")
	class Execute {

		@Test
		@DisplayName("콜백이 정상 종료하는 경우 커밋하고 콜백의 반환값을 돌려준다")
		void commitTest() {
			final int got = transactionTemplate.execute(() -> {
				jdbcTemplate.update(INSERT_ITEM_SQL, 1);
				return jdbcTemplate.update(INSERT_ITEM_SQL, 2);
			});

			assertThat(got).isEqualTo(1);
			assertThat(TransactionSynchronizationManager.getConnection()).isNull();
			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).containsExactly(1, 2);
		}

		@Test
		@DisplayName("콜백에서 예외가 발생하는 경우 롤백하고 발생한 예외를 그대로 던진다")
		void rollbackTest() {
			final IllegalStateException want = new IllegalStateException("콜백 실패");

			assertThatThrownBy(() -> transactionTemplate.execute(() -> {
				jdbcTemplate.update(INSERT_ITEM_SQL, 1);
				throw want;
			})).isSameAs(want);

			assertThat(TransactionSynchronizationManager.getConnection()).isNull();
			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).isEmpty();
		}

		@Test
		@DisplayName("콜백에서 Error가 발생하는 경우에도 롤백한다")
		void rollbackOnErrorTest() {
			final AssertionError want = new AssertionError("콜백 실패");

			assertThatThrownBy(() -> transactionTemplate.execute(() -> {
				jdbcTemplate.update(INSERT_ITEM_SQL, 1);
				throw want;
			})).isSameAs(want);

			assertThat(TransactionSynchronizationManager.getConnection()).isNull();
			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).isEmpty();
		}
	}

	@Nested
	@DisplayName("TransactionTemplate - executeWithoutResult")
	class ExecuteWithoutResult {

		@Test
		@DisplayName("콜백이 정상 종료하는 경우 트랜잭션에서 추가한 행이 모두 조회된다")
		void commitTest() {
			transactionTemplate.executeWithoutResult(() -> {
				jdbcTemplate.update(INSERT_ITEM_SQL, 1);
				jdbcTemplate.update(INSERT_ITEM_SQL, 2);
			});

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).containsExactly(1, 2);
		}

		@Test
		@DisplayName("콜백에서 예외가 발생하는 경우 롤백하고 발생한 예외를 그대로 던진다")
		void rollbackTest() {
			final IllegalStateException want = new IllegalStateException("콜백 실패");

			assertThatThrownBy(() -> transactionTemplate.executeWithoutResult(() -> {
				jdbcTemplate.update(INSERT_ITEM_SQL, 1);
				throw want;
			})).isSameAs(want);

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).isEmpty();
		}
	}
}
