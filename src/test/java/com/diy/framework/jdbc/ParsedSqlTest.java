package com.diy.framework.jdbc;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ParsedSqlTest {

    @Test
    @DisplayName(":name 파라미터를 ?로 치환하고 이름을 순서대로 수집합니다.")
    void parseBasic() {
        ParsedSql parsed = ParsedSql.parse(":a and :b");

        assertThat(parsed.sql()).isEqualTo("? and ?");
        assertThat(parsed.paramNames()).containsExactly("a", "b");
    }

    @Test
    @DisplayName("같은 이름이 반복되면 이름과 값이 반복해서 나옵니다.")
    void parseRepeatedName() {
        ParsedSql parsed = ParsedSql.parse(":id or :id");

        assertThat(parsed.paramNames()).containsExactly("id", "id");
        assertThat(parsed.argsFrom(Map.of("id", 1))).containsExactly(1, 1);
    }

    @Test
    @DisplayName("작은따옴표 리터럴 안의 :는 치환하지 않습니다.")
    void ignoreColonInLiteral() {
        ParsedSql parsed = ParsedSql.parse("select '10:30'");

        assertThat(parsed.sql()).isEqualTo("select '10:30'");
        assertThat(parsed.paramNames()).isEmpty();
    }

    @Test
    @DisplayName("이스케이프된 따옴표('')가 있어도 뒤의 파라미터를 인식합니다.")
    void escapedQuote() {
        ParsedSql parsed = ParsedSql.parse("'it''s' and :a");

        assertThat(parsed.sql()).isEqualTo("'it''s' and ?");
        assertThat(parsed.paramNames()).containsExactly("a");
    }

    @Test
    @DisplayName(":: 캐스팅은 파라미터로 취급하지 않습니다.")
    void castOperator() {
        ParsedSql cast = ParsedSql.parse("select x::int");
        assertThat(cast.sql()).isEqualTo("select x::int");
        assertThat(cast.paramNames()).isEmpty();

        ParsedSql mixed = ParsedSql.parse("x::int = :a");
        assertThat(mixed.sql()).isEqualTo("x::int = ?");
        assertThat(mixed.paramNames()).containsExactly("a");
    }

    @Test
    @DisplayName("줄 주석 안의 따옴표와 :name은 무시하고 다음 줄의 파라미터는 치환합니다.")
    void lineComment() {
        ParsedSql parsed = ParsedSql.parse("-- member's :x\nselect * from member where member_id = :memberId");

        assertThat(parsed.sql()).isEqualTo("-- member's :x\nselect * from member where member_id = ?");
        assertThat(parsed.paramNames()).containsExactly("memberId");
    }

    @Test
    @DisplayName("블록 주석 안의 따옴표와 :name은 무시합니다.")
    void blockComment() {
        ParsedSql parsed = ParsedSql.parse("/* :x 'y */ :a");

        assertThat(parsed.sql()).isEqualTo("/* :x 'y */ ?");
        assertThat(parsed.paramNames()).containsExactly("a");
    }

    @Test
    @DisplayName("닫히지 않은 블록 주석은 문자열 끝까지 주석으로 봅니다.")
    void unclosedBlockComment() {
        ParsedSql parsed = ParsedSql.parse(":a /* :x");

        assertThat(parsed.sql()).isEqualTo("? /* :x");
        assertThat(parsed.paramNames()).containsExactly("a");
    }

    @Test
    @DisplayName("파라미터가 없는 SQL은 원본 그대로 반환합니다.")
    void noParams() {
        String sql = "select * from member";
        ParsedSql parsed = ParsedSql.parse(sql);

        assertThat(parsed.sql()).isEqualTo(sql);
        assertThat(parsed.paramNames()).isEmpty();
    }

    @Test
    @DisplayName("argsFrom은 Map 순서와 무관하게 파라미터 이름 순서대로 값을 만듭니다.")
    void argsFromOrder() {
        ParsedSql parsed = ParsedSql.parse(":a, :b");
        Map<String, Object> params = new HashMap<>();
        params.put("b", 2);
        params.put("a", 1);

        assertThat(parsed.argsFrom(params)).containsExactly(1, 2);
    }

    @Test
    @DisplayName("값이 없는 키가 있으면 IllegalArgumentException이 발생합니다.")
    void argsFromMissingKey() {
        ParsedSql parsed = ParsedSql.parse(":a, :b");

        assertThatThrownBy(() -> parsed.argsFrom(Map.of("a", 1)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("b");
    }

    @Test
    @DisplayName("값이 null인 키는 null로 허용합니다.")
    void argsFromNullValue() {
        ParsedSql parsed = ParsedSql.parse(":a, :b");
        Map<String, Object> params = new HashMap<>();
        params.put("a", null);
        params.put("b", 2);

        assertThat(parsed.argsFrom(params)).containsExactly(null, 2);
    }

    @Test
    @DisplayName("params가 null이면 메시지와 함께 NullPointerException이 발생합니다.")
    void argsFromNullParams() {
        ParsedSql parsed = ParsedSql.parse(":a");

        assertThatThrownBy(() -> parsed.argsFrom(null))
                .isInstanceOf(NullPointerException.class)
                .hasMessageContaining("params는 null일 수 없습니다");
    }

    @Test
    @DisplayName("SQL에 쓰이지 않은 남는 키는 무시합니다.")
    void argsFromIgnoresExtraKeys() {
        ParsedSql parsed = ParsedSql.parse(":a");

        assertThat(parsed.argsFrom(Map.of("a", 1, "extra", 9))).containsExactly(1);
    }
}
