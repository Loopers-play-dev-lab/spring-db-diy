package com.diy.framework.transaction;

import com.diy.framework.context.annotation.Component;
import com.diy.framework.datasource.TransactionAwareDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 작업 하나를 트랜잭션으로 감싼다. 성공하면 commit, 예외가 나면 rollback.
 * <p>
 * 트랜잭션은 스레드마다 따로다.
 * 중첩 호출은 바깥 트랜잭션에 참여하며, commit 과 rollback 은 가장 바깥에서만 한다.
 */
@Component
public class TransactionTemplate {

    private final TransactionAwareDataSource dataSource;

    public TransactionTemplate(final TransactionAwareDataSource dataSource) {
        this.dataSource = dataSource;
    }

    public void execute(final Runnable action) {
        if (dataSource.isBound()) {
            action.run();
            return;
        }

        try (Connection connection = dataSource.bind()) {
            connection.setAutoCommit(false);
            try {
                action.run();
                connection.commit();
            } catch (SQLException | RuntimeException | Error e) {
                connection.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("트랜잭션 처리 실패", e);
        } finally {
            dataSource.unbind();
        }
    }
}
