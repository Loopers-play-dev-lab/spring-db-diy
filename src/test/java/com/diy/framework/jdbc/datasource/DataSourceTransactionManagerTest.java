package com.diy.framework.jdbc.datasource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.lang.reflect.Proxy;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.RowMapper;
import com.diy.framework.transaction.PlatformTransactionManager;
import com.diy.framework.transaction.TransactionException;
import com.diy.framework.transaction.TransactionStatus;
import com.diy.framework.transaction.support.TransactionSynchronizationManager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class DataSourceTransactionManagerTest {

	private static final String URL = "jdbc:h2:mem:transactionmanager;DB_CLOSE_DELAY=-1";
	private static final String USERNAME = "sa";
	private static final String PASSWORD = "";
	private static final long TIMEOUT_MILLIS = 500;

	private static final String INSERT_ITEM_SQL = "insert into item(id) values (?)";
	private static final String SELECT_ALL_ITEMS_SQL = "select id from item order by id";

	private static final RowMapper<Integer> ID_ROW_MAPPER = rs -> rs.getInt("id");

	private DataSource dataSource;
	private JdbcTemplate jdbcTemplate;
	private PlatformTransactionManager transactionManager;

	@BeforeEach
	void setUp() throws SQLException {
		dataSource = new DiyConnectionPool(new DriverManagerDataSource(URL, USERNAME, PASSWORD), 1, TIMEOUT_MILLIS);
		jdbcTemplate = new JdbcTemplate(dataSource);
		transactionManager = new DataSourceTransactionManager(dataSource);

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
	@DisplayName("DataSourceTransactionManager - getTransaction")
	class GetTransaction {

		@Test
		@DisplayName("진행 중인 트랜잭션이 없는 경우 새 트랜잭션을 시작한다")
		void newTransactionTest() {
			final TransactionStatus status = transactionManager.getTransaction();

			assertThat(status.isNewTransaction()).isTrue();
			assertThat(TransactionSynchronizationManager.getConnection()).isNotNull();
		}

		@Test
		@DisplayName("이미 진행 중인 트랜잭션이 있는 경우 같은 커넥션으로 기존 트랜잭션에 참여한다")
		void participateTest() {
			transactionManager.getTransaction();
			final Connection want = TransactionSynchronizationManager.getConnection();

			final TransactionStatus status = transactionManager.getTransaction();

			assertThat(status.isNewTransaction()).isFalse();
			assertThat(TransactionSynchronizationManager.getConnection()).isSameAs(want);
		}
	}

	@Nested
	@DisplayName("DataSourceTransactionManager - 기존 트랜잭션 참여")
	class Participation {

		@Test
		@DisplayName("안쪽과 바깥쪽이 모두 커밋하는 경우 양쪽에서 추가한 행이 모두 조회된다")
		void commitBothTest() {
			final TransactionStatus outer = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 1);
			final TransactionStatus inner = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 2);

			transactionManager.commit(inner);
			transactionManager.commit(outer);

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).containsExactly(1, 2);
		}

		@Test
		@DisplayName("안쪽이 커밋해도 바깥쪽이 롤백하는 경우 양쪽에서 추가한 행이 모두 조회되지 않는다")
		void rollbackOuterTest() {
			final TransactionStatus outer = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 1);
			final TransactionStatus inner = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 2);

			transactionManager.commit(inner);
			transactionManager.rollback(outer);

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).isEmpty();
		}

		@Test
		@DisplayName("안쪽이 롤백했는데 바깥쪽이 커밋하는 경우 전체가 롤백되고 TransactionException 예외가 발생한다")
		void rollbackInnerTest() {
			final TransactionStatus outer = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 1);
			final TransactionStatus inner = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 2);
			transactionManager.rollback(inner);

			assertThatThrownBy(() -> transactionManager.commit(outer))
				.isInstanceOf(TransactionException.class)
				.hasMessage("참여한 트랜잭션이 롤백을 요청해 전체 트랜잭션을 롤백했습니다.");

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).isEmpty();
		}

		@Test
		@DisplayName("안쪽 롤백으로 전체가 롤백된 경우 다음 트랜잭션은 정상적으로 커밋된다")
		void commitAfterRollbackOnlyTest() {
			final TransactionStatus outer = transactionManager.getTransaction();
			transactionManager.rollback(transactionManager.getTransaction());
			transactionManager.rollback(outer);

			final TransactionStatus next = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 1);
			transactionManager.commit(next);

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).containsExactly(1);
		}
	}

	@Nested
	@DisplayName("DataSourceTransactionManager - commit")
	class Commit {

		@Test
		@DisplayName("커밋하는 경우 트랜잭션에서 추가한 행이 모두 조회된다")
		void commitTest() {
			final TransactionStatus status = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 1);
			jdbcTemplate.update(INSERT_ITEM_SQL, 2);

			transactionManager.commit(status);

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).containsExactly(1, 2);
		}

		@Test
		@DisplayName("커밋하는 경우 커넥션이 자동 커밋 상태로 풀에 반납된다")
		void releaseConnectionTest() throws SQLException {
			final TransactionStatus status = transactionManager.getTransaction();

			transactionManager.commit(status);

			assertThat(TransactionSynchronizationManager.getConnection()).isNull();
			try (Connection con = dataSource.getConnection()) {
				assertThat(con.getAutoCommit()).isTrue();
			}
		}

		@Test
		@DisplayName("커밋에 실패하는 경우 롤백한 뒤 커넥션을 닫고 TransactionException 예외가 발생한다")
		void commitFailureTest() {
			final List<String> calls = new ArrayList<>();
			final Connection commitFailingConnection = (Connection)Proxy.newProxyInstance(
				getClass().getClassLoader(),
				new Class<?>[] {Connection.class},
				(proxy, method, args) -> {
					calls.add(method.getName());
					if (method.getName().equals("commit")) {
						throw new SQLException("커밋 실패");
					}
					return null;
				}
			);
			final PlatformTransactionManager failingTransactionManager =
				new DataSourceTransactionManager(() -> commitFailingConnection);
			final TransactionStatus status = failingTransactionManager.getTransaction();

			assertThatThrownBy(() -> failingTransactionManager.commit(status))
				.isInstanceOf(TransactionException.class)
				.hasRootCauseMessage("커밋 실패");

			assertThat(status.isCompleted()).isTrue();
			assertThat(calls).containsExactly("setAutoCommit", "commit", "rollback", "setAutoCommit", "close");
			assertThat(TransactionSynchronizationManager.getConnection()).isNull();
		}

		@Test
		@DisplayName("이미 완료된 트랜잭션인 경우 TransactionException 예외가 발생한다")
		void alreadyCompletedTest() {
			final TransactionStatus status = transactionManager.getTransaction();
			transactionManager.commit(status);

			assertThatThrownBy(() -> transactionManager.commit(status))
				.isInstanceOf(TransactionException.class)
				.hasMessage("이미 완료된 트랜잭션입니다.");
		}
	}

	@Nested
	@DisplayName("DataSourceTransactionManager - rollback")
	class Rollback {

		@Test
		@DisplayName("롤백하는 경우 트랜잭션에서 추가한 행이 조회되지 않는다")
		void rollbackTest() {
			final TransactionStatus status = transactionManager.getTransaction();
			jdbcTemplate.update(INSERT_ITEM_SQL, 1);

			transactionManager.rollback(status);

			assertThat(jdbcTemplate.query(SELECT_ALL_ITEMS_SQL, ID_ROW_MAPPER)).isEmpty();
		}

		@Test
		@DisplayName("롤백하는 경우 커넥션이 자동 커밋 상태로 풀에 반납된다")
		void releaseConnectionTest() throws SQLException {
			final TransactionStatus status = transactionManager.getTransaction();

			transactionManager.rollback(status);

			assertThat(TransactionSynchronizationManager.getConnection()).isNull();
			try (Connection con = dataSource.getConnection()) {
				assertThat(con.getAutoCommit()).isTrue();
			}
		}

		@Test
		@DisplayName("이미 완료된 트랜잭션인 경우 TransactionException 예외가 발생한다")
		void alreadyCompletedTest() {
			final TransactionStatus status = transactionManager.getTransaction();
			transactionManager.rollback(status);

			assertThatThrownBy(() -> transactionManager.rollback(status))
				.isInstanceOf(TransactionException.class)
				.hasMessage("이미 완료된 트랜잭션입니다.");
		}
	}
}
