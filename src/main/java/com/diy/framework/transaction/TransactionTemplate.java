package com.diy.framework.transaction;

import com.diy.framework.context.annotation.Component;
import com.diy.app.datasource.TransactionAwareDataSource;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 작업 하나를 트랜잭션으로 감싼다. 성공하면 commit, 예외가 나면 rollback.
 * <p>
 * Repository 와 같은 Connection 빈을 쓰는 것이 전제다.
 * 중첩 호출과 멀티 스레드는 지원하지 않는다.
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
