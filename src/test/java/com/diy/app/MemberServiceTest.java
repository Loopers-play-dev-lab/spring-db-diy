package com.diy.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.diy.framework.jdbc.datasource.DataSourceTransactionManager;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class MemberServiceTest extends DbTest {

	private final MemberRepository memberRepository = new MemberRepository(dataSource);
	private final MemberService memberService =
		new MemberService(new DataSourceTransactionManager(dataSource), memberRepository);

	@Nested
	@DisplayName("MemberService - transfer")
	class Transfer {

		@Test
		@DisplayName("정상 이체하는 경우 보낸 회원의 잔액은 줄고 받은 회원의 잔액은 늘어난다")
		void transferTest() {
			memberRepository.save(new Member("memberA", 10000));
			memberRepository.save(new Member("memberB", 10000));

			memberService.transfer("memberA", "memberB", 2000);

			assertThat(memberRepository.findById("memberA").orElseThrow().getMoney()).isEqualTo(8000);
			assertThat(memberRepository.findById("memberB").orElseThrow().getMoney()).isEqualTo(12000);
		}

		@Test
		@DisplayName("이체 도중 예외가 발생하는 경우 출금도 롤백되어 두 회원의 잔액이 유지된다")
		void rollbackWhenTransferFailsTest() {
			memberRepository.save(new Member("memberA", 10000));
			memberRepository.save(new Member("ex", 10000));

			assertThatThrownBy(() -> memberService.transfer("memberA", "ex", 2000))
				.isInstanceOf(IllegalStateException.class);

			assertThat(memberRepository.findById("memberA").orElseThrow().getMoney()).isEqualTo(10000);
			assertThat(memberRepository.findById("ex").orElseThrow().getMoney()).isEqualTo(10000);
		}
	}
}
