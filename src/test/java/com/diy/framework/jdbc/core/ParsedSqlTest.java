package com.diy.framework.jdbc.core;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParsedSqlTest {

    @Test
    @DisplayName("단일 파라미터를 ? 로 치환하고 이름을 기록한다")
    void singleParameter() {
        final ParsedSql parsed = ParsedSql.parse("select * from member where member_id = :memberId");

        assertThat(parsed.sql()).isEqualTo("select * from member where member_id = ?");
        assertThat(parsed.paramNames()).containsExactly("memberId");
    }

    @Test
    @DisplayName("여러 파라미터는 등장 순서대로 기록한다")
    void multipleParameters() {
        final ParsedSql parsed = ParsedSql.parse("update member set money = :money where member_id = :memberId");

        assertThat(parsed.sql()).isEqualTo("update member set money = ? where member_id = ?");
        assertThat(parsed.paramNames()).containsExactly("money", "memberId");
    }

    @Test
    @DisplayName("같은 이름이 반복되면 ? 도 이름도 반복된다")
    void repeatedParameter() {
        final ParsedSql parsed = ParsedSql.parse("select * from member where a = :name or b = :name and c > :age");

        assertThat(parsed.sql()).isEqualTo("select * from member where a = ? or b = ? and c > ?");
        assertThat(parsed.paramNames()).containsExactly("name", "name", "age");
    }

    @Test
    @DisplayName("파라미터가 없으면 SQL 을 그대로 둔다")
    void noParameter() {
        final ParsedSql parsed = ParsedSql.parse("select * from member");

        assertThat(parsed.sql()).isEqualTo("select * from member");
        assertThat(parsed.paramNames()).isEmpty();
    }

    @Test
    @DisplayName("이름은 영문, 숫자, _ 로만 이루어지고 다른 문자에서 끝난다")
    void nameBoundary() {
        final ParsedSql parsed = ParsedSql.parse("select * from member where id in (:id_1,:id2)");

        assertThat(parsed.sql()).isEqualTo("select * from member where id in (?,?)");
        assertThat(parsed.paramNames()).containsExactly("id_1", "id2");
    }

    @Test
    @DisplayName(":: 캐스팅은 파라미터로 취급하지 않는다")
    void castIsNotParameter() {
        final ParsedSql parsed = ParsedSql.parse("select member_id::text from member where money = :money");

        assertThat(parsed.sql()).isEqualTo("select member_id::text from member where money = ?");
        assertThat(parsed.paramNames()).containsExactly("money");
    }

    @Test
    @DisplayName("이름 순서대로 Map 에서 값을 꺼내 인자 배열을 만든다")
    void toArgs() {
        final ParsedSql parsed = ParsedSql.parse("select * from member where a = :name or b = :name and c > :age");

        final Object[] args = parsed.toArgs(Map.of("name", "memberA", "age", 20));

        assertThat(args).containsExactly("memberA", "memberA", 20);
    }

    @Test
    @DisplayName("Map 에 없는 이름이 있으면 예외가 발생한다")
    void missingParameter() {
        final ParsedSql parsed = ParsedSql.parse("select * from member where member_id = :memberId");

        assertThatThrownBy(() -> parsed.toArgs(Map.of("other", 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("memberId");
    }

    @Test
    @DisplayName("값이 null 인 파라미터는 누락이 아니라 null 로 바인딩한다")
    void nullValueIsAllowed() {
        final ParsedSql parsed = ParsedSql.parse("update member set money = :money");
        final Map<String, Object> params = new java.util.HashMap<>();
        params.put("money", null);

        assertThat(parsed.toArgs(params)).containsExactly((Object) null);
    }
}
