package com.diy.framework.jdbc.datasource;

import com.diy.framework.tx.TransactionStatus;
import com.diy.framework.tx.support.TransactionSynchronizationManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;

import static com.diy.framework.jdbc.TestDbConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DataSourceTransactionManagerTest {

    private DataSource dataSource;
    private DataSourceTransactionManager txManager;

    @BeforeEach
    void setUp() throws SQLException {
        dataSource = new ConnectionPool(H2_URL, H2_USERNAME, H2_PASSWORD, 1);
        txManager = new DataSourceTransactionManager(dataSource);
    }

    @Test
    @DisplayName("트랜잭션을 시작하면 현재 스레드에 커넥션이 바인딩된다.")
    void bindConnection() {
        TransactionStatus status = txManager.getTransaction();

        assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNotNull();

        txManager.rollback(status);
    }

    @Nested
    @DisplayName("트랜잭션을 끝내면")
    class EndTransaction {
        @Test
        @DisplayName("커밋 후 바인딩이 해제된다.")
        void commit() {
            TransactionStatus status = txManager.getTransaction();

            txManager.commit(status);

            assertThat(status.isCompleted()).isTrue();
            assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
        }

        @Test
        @DisplayName("롤백 후 바인딩이 해제된다.")
        void rollback() {
            TransactionStatus status = txManager.getTransaction();

            txManager.rollback(status);

            assertThat(status.isCompleted()).isTrue();
            assertThat(TransactionSynchronizationManager.getResource(dataSource)).isNull();
        }
    }

    @Test
    @DisplayName("이미 끝난 트랜잭션은 다시 커밋하거나 롤백할 수 없다.")
    void completedTransaction() {
        TransactionStatus status = txManager.getTransaction();
        txManager.commit(status);

        assertThat(status.isCompleted()).isTrue();
        assertThatThrownBy(() -> txManager.commit(status))
                .isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> txManager.rollback(status))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    @DisplayName("커넥션을 반납하기 때문에 트랜잭션을 반복해서 시작할 수 있다.")
    void releaseConnection() {
        for (int i = 0; i < 3; i++) {
            TransactionStatus status = txManager.getTransaction();
            txManager.commit(status);
        }
    }

}