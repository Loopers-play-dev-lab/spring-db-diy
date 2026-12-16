package com.diy.framework.jdbc;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class NamedParameterSqlParserTest {

    private final NamedParameterSqlParser parser = new NamedParameterSqlParser();

    @Test
    void replacesNamesInOrder() {
        ParsedSql parsed = parser.parse("UPDATE member SET money = :money WHERE member_id = :memberId");

        assertThat(parsed.sql()).isEqualTo("UPDATE member SET money = ? WHERE member_id = ?");
        assertThat(parsed.parameterNames()).containsExactly("money", "memberId");
    }

    @Test
    void keepsRepeatedNames() {
        ParsedSql parsed = parser.parse("a = :value OR b = :value");

        assertThat(parsed.sql()).isEqualTo("a = ? OR b = ?");
        assertThat(parsed.parameterNames()).containsExactly("value", "value");
    }

    @Test
    void distinguishesNamesWithSamePrefix() {
        ParsedSql parsed = parser.parse("VALUES (:member,:memberId)");

        assertThat(parsed.sql()).isEqualTo("VALUES (?,?)");
        assertThat(parsed.parameterNames()).containsExactly("member", "memberId");
    }

    @Test
    void ignoresColonInsideQuotes() {
        ParsedSql parsed = parser.parse("a = 'it''s :no' AND \"b:no\" = :yes AND `c:no` = '12:30'");

        assertThat(parsed.sql()).isEqualTo("a = 'it''s :no' AND \"b:no\" = ? AND `c:no` = '12:30'");
        assertThat(parsed.parameterNames()).containsExactly("yes");
    }

    @Test
    void ignoresDoubleColonCast() {
        ParsedSql parsed = parser.parse("SELECT id::int WHERE id = :id");

        assertThat(parsed.sql()).isEqualTo("SELECT id::int WHERE id = ?");
        assertThat(parsed.parameterNames()).containsExactly("id");
    }

    @Test
    void returnsSameSqlWhenNoParameter() {
        ParsedSql parsed = parser.parse("SELECT * FROM member");

        assertThat(parsed.sql()).isEqualTo("SELECT * FROM member");
        assertThat(parsed.parameterNames()).isEmpty();
    }
}
