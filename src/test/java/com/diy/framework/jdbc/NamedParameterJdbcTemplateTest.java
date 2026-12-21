package com.diy.framework.jdbc;

import static org.assertj.core.api.Assertions.*;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class NamedParameterJdbcTemplateTest {

	@Nested
	@DisplayName("parse: :name 을 ? 로 바꾸고 이름을 순서대로 모은다")
	class Parse {

		@Test
		@DisplayName("일반 파라미터는 순서대로 잡는다")
		void plainParameters() {
			final NamedParameterJdbcTemplate.ParsedSql parsed = NamedParameterJdbcTemplate.parse(
				"update member set money = :money where member_id = :memberId");

			assertThat(parsed.sql()).isEqualTo("update member set money = ? where member_id = ?");
			assertThat(parsed.names()).containsExactly("money", "memberId");
		}

		@Test
		@DisplayName("숫자, 밑줄이 섞인 이름도 잡는다")
		void namesWithDigitsAndUnderscore() {
			final NamedParameterJdbcTemplate.ParsedSql parsed = NamedParameterJdbcTemplate.parse(
				"select * from member where money = :money2 and member_id = :_id");

			assertThat(parsed.names()).containsExactly("money2", "_id");
		}

		@Test
		@DisplayName("문자열 안의 시간(10:30:00)은 파라미터가 아니다")
		void timeInsideStringLiteral() {
			final NamedParameterJdbcTemplate.ParsedSql parsed = NamedParameterJdbcTemplate.parse(
				"select * from orders where created_at > '2026-12-16 10:30:00' and member_id = :memberId");

			assertThat(parsed.sql())
				.isEqualTo("select * from orders where created_at > '2026-12-16 10:30:00' and member_id = ?");
			assertThat(parsed.names()).containsExactly("memberId");
		}

		@Test
		@DisplayName("문자열 안의 :문자 도 파라미터가 아니다")
		void colonWordInsideStringLiteral() {
			final NamedParameterJdbcTemplate.ParsedSql parsed = NamedParameterJdbcTemplate.parse(
				"select * from member where memo = 'a:b' and member_id = :memberId");

			assertThat(parsed.sql()).isEqualTo("select * from member where memo = 'a:b' and member_id = ?");
			assertThat(parsed.names()).containsExactly("memberId");
		}

		@Test
		@DisplayName("이스케이프된 따옴표('') 뒤에서도 따옴표 안/밖을 올바르게 구분한다")
		void escapedQuote() {
			final NamedParameterJdbcTemplate.ParsedSql parsed = NamedParameterJdbcTemplate.parse(
				"select * from member where memo = 'it''s :not' and member_id = :memberId");

			assertThat(parsed.names()).containsExactly("memberId");
		}

		@Test
		@DisplayName("큰따옴표 식별자 안의 : 는 파라미터가 아니다")
		void colonInsideQuotedIdentifier() {
			final NamedParameterJdbcTemplate.ParsedSql parsed = NamedParameterJdbcTemplate.parse(
				"select \"a:b\" from member where member_id = :memberId");

			assertThat(parsed.names()).containsExactly("memberId");
		}

		@Test
		@DisplayName(":: 캐스팅은 파라미터가 아니다")
		void doubleColonCast() {
			final NamedParameterJdbcTemplate.ParsedSql parsed = NamedParameterJdbcTemplate.parse(
				"select money::text from member where member_id = :memberId");

			assertThat(parsed.sql()).isEqualTo("select money::text from member where member_id = ?");
			assertThat(parsed.names()).containsExactly("memberId");
		}

		@Test
		@DisplayName("같은 이름을 두 번 쓰면 두 번 잡는다")
		void sameNameTwice() {
			final NamedParameterJdbcTemplate.ParsedSql parsed = NamedParameterJdbcTemplate.parse(
				"select * from member where member_id = :id or member_id = :id");

			assertThat(parsed.names()).containsExactly("id", "id");
		}
	}

	@Nested
	@DisplayName("H2 에 실제로 실행한다")
	class Execute {
		private static final String URL = "jdbc:h2:mem:namedParamTest;DB_CLOSE_DELAY=-1";
		private static final String USERNAME = "sa";
		private static final String PASSWORD = "";
		private static final RowMapper<String> MEMBER_ID = rs -> rs.getString("member_id");

		private NamedParameterJdbcTemplate template;

		@BeforeEach
		void setUp() throws SQLException {
			try (Connection connection = DriverManager.getConnection(
				URL + ";INIT=RUNSCRIPT FROM 'classpath:schema.sql'", USERNAME, PASSWORD)) {
			}
			template = new NamedParameterJdbcTemplate(new JdbcTemplate(
				new ConnectionPool(new DriverManagerDataSource(URL, USERNAME, PASSWORD), 2, 100)));
			template.update("insert into member(member_id, money) values(:memberId, :money)",
				Map.of("memberId", "memberA", "money", 10000));
		}

		@Test
		@DisplayName("리뷰 예시: 문자열 안에 시간이 있어도 조회된다")
		void queryWithTimeLiteral() throws SQLException {
			final String found = template.queryForObject(
				"select member_id from member where member_id = :memberId and '10:30:00' = '10:30:00'",
				Map.of("memberId", "memberA"), MEMBER_ID);

			assertThat(found).isEqualTo("memberA");
		}

		@Test
		@DisplayName("문자열 안에 :문자 가 있어도 조회된다")
		void queryWithColonWordLiteral() throws SQLException {
			final List<String> found = template.query(
				"select member_id from member where member_id = :memberId and 'a:b' = 'a:b'",
				Map.of("memberId", "memberA"), MEMBER_ID);

			assertThat(found).containsExactly("memberA");
		}

		@Test
		@DisplayName("Map 에 없는 이름이면 예외를 던진다")
		void missingParameter() {
			assertThatThrownBy(() -> template.queryForObject(
				"select member_id from member where member_id = :memberId",
				Map.of(), MEMBER_ID))
				.isInstanceOf(IllegalArgumentException.class)
				.hasMessageContaining("memberId");
		}

		@Test
		@DisplayName("queryForObject 결과가 여러 건이면 예외를 던진다")
		void queryForObjectWithMultipleRows() throws SQLException {
			template.update("insert into member(member_id, money) values(:memberId, :money)",
				Map.of("memberId", "memberB", "money", 20000));

			assertThatThrownBy(() -> template.queryForObject(
				"select member_id from member", Map.of(), MEMBER_ID))
				.isInstanceOf(IncorrectResultSizeException.class)
				.hasMessageContaining("2건");
		}

		@Test
		@DisplayName("queryForObject 결과가 없으면 null 을 돌려준다")
		void queryForObjectWithNoRow() throws SQLException {
			final String found = template.queryForObject(
				"select member_id from member where member_id = :memberId",
				Map.of("memberId", "nobody"), MEMBER_ID);

			assertThat(found).isNull();
		}
	}
}
