package com.diy.framework.tx;

import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceTransactionManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static com.diy.framework.jdbc.TestDbConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransactionTemplateTest {

    private DataSource dataSource;
    private JdbcTemplate jdbcTemplate;
    private TransactionTemplate txTemplate;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, 1);
        jdbcTemplate = new JdbcTemplate(dataSource);
        txTemplate = new TransactionTemplate(new DataSourceTransactionManager(dataSource));

        try (Connection con = dataSource.getConnection();
            Statement stmt = con.createStatement()) {
            stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    @Test
    @DisplayName("콜백은 트랜잭션 안에서 실행되고, 반환값을 그대로 돌려준다.")
    void execute() {
        String result = txTemplate.execute(status -> {
            assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNotNull();
            return "result";
        });

        assertThat(result).isEqualTo("result");
        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
    }

    @Test
    @DisplayName("콜백이 정상 종료되면 커밋된다.")
    void commit() {
        txTemplate.executeWithoutResult(status -> insertMember("memberA", 10000));

        assertThat(countMember("memberA")).isEqualTo(1);
    }

    @Test
    @DisplayName("콜백이 예외를 던지면 롤백이되고, 같은 예외가 그대로 전파된다.")
    void rollback() {
        RuntimeException exception = new IllegalStateException("test exception");

        assertThatThrownBy(() -> txTemplate.executeWithoutResult(status -> {
            insertMember("memberA", 10000);
            throw exception;
        })).isSameAs(exception);

        assertThat(countMember("memberA")).isZero();
        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
    }

    private void insertMember(String memberId, int money) {
        String sql = "insert into member (member_id, money) values (?, ?)";
        jdbcTemplate.update(sql, memberId, money);
    }

    private int countMember(String memberId) {
        String sql = "select count(*) from member where member_id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> rs.getInt(1), memberId);
    }

}