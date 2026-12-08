package com.diy.framework.transaction;

import com.diy.framework.context.annotation.Component;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 작업 하나를 트랜잭션으로 감싼다. 성공하면 commit, 예외가 나면 rollback.
 * <p>
 * Repository 와 같은 Connection 빈을 쓰는 것이 전제다.
 * 중첩 호출은 바깥 트랜잭션에 참여하며, commit 과 rollback 은 가장 바깥에서만 한다.
 * 멀티 스레드는 지원하지 않는다.
 */
@Component
public class TransactionTemplate {

    private final Connection connection;

    public TransactionTemplate(final Connection connection) {
        this.connection = connection;
    }

    public void execute(final Runnable action) {
        try {
            if (!connection.getAutoCommit()) {
                action.run();
                return;
            }
            connection.setAutoCommit(false);
            try {
                action.run();
                connection.commit();
            } catch (SQLException | RuntimeException | Error e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("트랜잭션 처리 실패", e);
        }
    }
}
