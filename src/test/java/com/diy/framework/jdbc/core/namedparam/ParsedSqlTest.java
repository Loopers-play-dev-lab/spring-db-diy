package com.diy.framework.jdbc.core.namedparam;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import org.junit.jupiter.api.Test;

class ParsedSqlTest {
    @Test
    void parseLeavesSqlWithoutParametersUnchanged() {
        String sql = "select member_id, money from member";

        assertThat(ParsedSql.parse(sql)).isEqualTo(new ParsedSql(sql, List.of()));
    }

    @Test
    void parseKeepsParameterNamesInOrderOfAppearance() {
        ParsedSql parsed = ParsedSql.parse("update member set money = :money where member_id = :memberId");

        assertThat(parsed)
                .isEqualTo(
                        new ParsedSql("update member set money = ? where member_id = ?", List.of("money", "memberId")));
    }

    @Test
    void parseKeepsRepeatedParameterNames() {
        ParsedSql parsed = ParsedSql.parse("select * from orders where buyer_id = :id or seller_id = :id");

        assertThat(parsed)
                .isEqualTo(
                        new ParsedSql("select * from orders where buyer_id = ? or seller_id = ?", List.of("id", "id")));
    }

    @Test
    void parseRecognizesParametersNextToParenthesesAndCommas() {
        ParsedSql parsed = ParsedSql.parse("insert into member (member_id, money) values (:memberId,:money)");

        assertThat(parsed)
                .isEqualTo(new ParsedSql(
                        "insert into member (member_id, money) values (?,?)", List.of("memberId", "money")));
    }

    @Test
    void parseRecognizesParameterDirectlyAfterOperator() {
        ParsedSql parsed = ParsedSql.parse("delete from member where member_id=:memberId");

        assertThat(parsed).isEqualTo(new ParsedSql("delete from member where member_id=?", List.of("memberId")));
    }

    @Test
    void parseIgnoresColonsFollowedByDigits() {
        String sql = "select * from orders where ordered_at > '12:30:00'";

        assertThat(ParsedSql.parse(sql)).isEqualTo(new ParsedSql(sql, List.of()));
    }
}
