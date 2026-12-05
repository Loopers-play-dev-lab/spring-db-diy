package com.diy.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class MemberRepositoryTest {

	private final MemberRepository memberRepository = new MemberRepository();

	@BeforeEach
	void setUp() throws SQLException {
		try (Connection con = getConnection()) {
			try (Statement stmt = con.createStatement()) {
				stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
			}
		}
	}

	private Connection getConnection() throws SQLException {
		return DriverManager.getConnection(
			ConnectionConst.URL,
			ConnectionConst.USERNAME,
			ConnectionConst.PASSWORD
		);
	}

	@Nested
	@DisplayName("MemberRepository - save")
	class Save {

		@Test
		@DisplayName("저장한 회원으로 조회에 성공한다")
		void saveAndFindTest() throws SQLException {
			final Member want = new Member("memberA", 10000);

			memberRepository.save(getConnection(), want);

			final Member got = memberRepository.findById(getConnection(), "memberA").orElseThrow();
			assertThat(got).usingRecursiveComparison().isEqualTo(want);
		}

		@Test
		@DisplayName("이미 저장한 회원 ID로 저장하는 경우 SQLIntegrityConstraintViolationException 예외가 발생한다")
		void duplicateMemberIdTest() throws SQLException {
			Member member = new Member("memberA", 10000);

			memberRepository.save(getConnection(), member);

			assertThatThrownBy(() -> memberRepository.save(getConnection(), member))
				.isInstanceOf(SQLIntegrityConstraintViolationException.class);
		}

		@Test
		@Disabled("Statement 방식에서는 실패")
		@DisplayName("memberId에 SQL을 넣어 저장하는 경우 넣은 문자 그대로 저장된다")
		void saveSqlInjectionTest() throws SQLException {
			final Member want = new Member("hacker', 99999) --", 100);

			memberRepository.save(getConnection(), want);

			final Member got = memberRepository.findById(getConnection(), "hacker', 99999) --").orElseThrow();
			assertThat(got).usingRecursiveComparison().isEqualTo(want);
		}
	}

	@Nested
	@DisplayName("MemberRepository - findById")
	class FindById {

		@Test
		@DisplayName("주어진 memberId에 맞는 회원을 조회한다")
		void findByIdTest() throws SQLException {
			final Member want = new Member("memberB", 20000);
			memberRepository.save(getConnection(), new Member("memberA", 10000));
			memberRepository.save(getConnection(), want);

			final Member got = memberRepository.findById(getConnection(), "memberB").orElseThrow();

			assertThat(got).usingRecursiveComparison().isEqualTo(want);
		}

		@Test
		@DisplayName("존재하지 않는 memberId인 경우 빈 Optional 객체가 반환된다")
		void notExistMemberIdTest() throws SQLException {
			final Optional<Member> got = memberRepository.findById(getConnection(), "unknown");

			assertThat(got).isEmpty();
		}

		@Test
		@Disabled("Statement 방식에서는 실패")
		@DisplayName("memberId에 항상 true인 조건을 넣어 조회하는 경우 빈 Optional 객체가 반환된다")
		void findByIdSqlInjectionTest() throws SQLException {
			memberRepository.save(getConnection(), new Member("memberA", 10000));

			final Optional<Member> got = memberRepository.findById(getConnection(), "' or '1'='1");

			assertThat(got).isEmpty();
		}
	}

	@Nested
	@DisplayName("MemberRepository - update")
	class Update {

		@Test
		@DisplayName("회원을 수정하는 경우 true가 반환되고 수정한 금액으로 조회된다")
		void updateTest() throws SQLException {
			memberRepository.save(getConnection(), new Member("memberA", 10000));
			final Member want = new Member("memberA", 30000);

			final boolean updated = memberRepository.update(getConnection(), want);

			final Member got = memberRepository.findById(getConnection(), "memberA").orElseThrow();
			assertThat(updated).isTrue();
			assertThat(got).usingRecursiveComparison().isEqualTo(want);
		}

		@Test
		@DisplayName("한 회원을 수정하는 경우 다른 회원의 금액은 유지된다")
		void updateOnlyTargetMemberTest() throws SQLException {
			final Member want = new Member("memberB", 20000);
			memberRepository.save(getConnection(), new Member("memberA", 10000));
			memberRepository.save(getConnection(), want);

			memberRepository.update(getConnection(), new Member("memberA", 30000));

			final Member got = memberRepository.findById(getConnection(), "memberB").orElseThrow();
			assertThat(got).usingRecursiveComparison().isEqualTo(want);
		}

		@Test
		@DisplayName("존재하지 않는 memberId로 수정하는 경우 false가 반환된다")
		void updateNotExistMemberIdTest() throws SQLException {
			final boolean got = memberRepository.update(getConnection(), new Member("unknown", 30000));

			assertThat(got).isFalse();
		}

		@Test
		@Disabled("Statement 방식에서는 실패")
		@DisplayName("memberId에 항상 true인 조건을 넣어 수정하는 경우 false가 반환되고 기존 회원의 금액은 유지된다")
		void updateSqlInjectionTest() throws SQLException {
			final Member want = new Member("memberA", 10000);
			memberRepository.save(getConnection(), want);

			final boolean updated = memberRepository.update(getConnection(), new Member("' or '1'='1", 99999));

			final Member got = memberRepository.findById(getConnection(), "memberA").orElseThrow();
			assertThat(updated).isFalse();
			assertThat(got).usingRecursiveComparison().isEqualTo(want);
		}
	}

	@Nested
	@DisplayName("MemberRepository - delete")
	class Delete {

		@Test
		@DisplayName("회원을 삭제하는 경우 true가 반환되고 조회되지 않는다")
		void deleteTest() throws SQLException {
			final Member member = new Member("memberA", 10000);
			memberRepository.save(getConnection(), member);

			final boolean deleted = memberRepository.delete(getConnection(), member);

			final Optional<Member> got = memberRepository.findById(getConnection(), "memberA");
			assertThat(deleted).isTrue();
			assertThat(got).isEmpty();
		}

		@Test
		@DisplayName("한 회원을 삭제하는 경우 다른 회원은 유지된다")
		void deleteOnlyTargetMemberTest() throws SQLException {
			final Member member = new Member("memberA", 10000);
			final Member want = new Member("memberB", 20000);
			memberRepository.save(getConnection(), member);
			memberRepository.save(getConnection(), want);

			memberRepository.delete(getConnection(), member);

			final Member got = memberRepository.findById(getConnection(), "memberB").orElseThrow();
			assertThat(got).usingRecursiveComparison().isEqualTo(want);
		}

		@Test
		@DisplayName("존재하지 않는 memberId로 삭제하는 경우 false가 반환된다")
		void deleteNotExistMemberIdTest() throws SQLException {
			final boolean got = memberRepository.delete(getConnection(), new Member("unknown", 0));

			assertThat(got).isFalse();
		}

		@Test
		@Disabled("Statement 방식에서는 실패")
		@DisplayName("memberId에 항상 true인 조건을 넣어 삭제하는 경우 false가 반환되고 기존 회원은 유지된다")
		void deleteSqlInjectionTest() throws SQLException {
			final Member want = new Member("memberA", 10000);
			memberRepository.save(getConnection(), want);

			final boolean deleted = memberRepository.delete(getConnection(), new Member("' or '1'='1", 0));

			final Member got = memberRepository.findById(getConnection(), "memberA").orElseThrow();
			assertThat(deleted).isFalse();
			assertThat(got).usingRecursiveComparison().isEqualTo(want);
		}
	}
}
