package com.diy.app.datasource;

import com.diy.app.Member;
import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.ConnectionUtil;
import com.diy.framework.transaction.TransactionTemplate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PooledDataSourceTest {

    private final List<Connection> physicalConnections = new ArrayList<>();

    @BeforeEach
    void setUp() throws SQLException {
        ConnectionUtil.initSchema();
    }

    @AfterEach
    void tearDown() throws SQLException {
        for (Connection connection : physicalConnections) {
            connection.close();
        }
    }

    @Test
    void reuseReturnedConnection() throws SQLException {
        PooledDataSource pool = pool(1, 100);

        Connection first = pool.getConnection();
        first.close();
        Connection second = pool.getConnection();

        assertThat(second.unwrap(Connection.class)).isSameAs(physicalConnections.get(0));
        assertThat(physicalConnections).hasSize(1);
    }

    @Test
    void failWhenExhausted() throws SQLException {
        PooledDataSource pool = pool(1, 100);
        pool.getConnection();

        assertThatThrownBy(pool::getConnection)
                .isInstanceOf(SQLException.class)
                .hasMessageContaining("사용할 수 있는 커넥션이 없습니다");
    }

    @Test
    void waitUntilReturned() throws Exception {
        PooledDataSource pool = pool(1, 3000);
        Connection borrowed = pool.getConnection();

        CompletableFuture<Boolean> waiter = CompletableFuture.supplyAsync(() -> {
            try (Connection connection = pool.getConnection()) {
                return true;
            } catch (SQLException e) {
                throw new IllegalStateException(e);
            }
        });
        borrowed.close();

        assertThat(waiter.get(5, TimeUnit.SECONDS)).isTrue();
    }

    @Test
    void closeTwiceReturnsOnce() throws SQLException {
        PooledDataSource pool = pool(1, 100);
        Connection connection = pool.getConnection();

        connection.close();
        connection.close();

        pool.getConnection();
        assertThatThrownBy(pool::getConnection).isInstanceOf(SQLException.class);
    }

    @Test
    void rejectUseAfterClose() throws SQLException {
        PooledDataSource pool = pool(1, 100);
        Connection connection = pool.getConnection();

        connection.close();

        assertThat(connection.isClosed()).isTrue();
        assertThatThrownBy(connection::createStatement).hasMessage("이미 반납한 커넥션입니다.");
    }

    @Test
    void rollbackUncommittedWorkOnReturn() throws SQLException {
        PooledDataSource pool = pool(1, 100);

        try (Connection connection = pool.getConnection();
             Statement statement = connection.createStatement()) {
            connection.setAutoCommit(false);
            statement.executeUpdate("insert into member(member_id, money) values ('1', 10000)");
        }

        try (Connection connection = pool.getConnection()) {
            assertThat(connection.getAutoCommit()).isTrue();
        }
        assertThat(repository(new TransactionAwareDataSource(pool)).findById("1").getMemberId()).isNull();
    }

    @Test
    void transactionUsesSingleConnection() throws SQLException {
        TransactionAwareDataSource dataSource = new TransactionAwareDataSource(pool(1, 100));
        TransactionTemplate transactionTemplate = new TransactionTemplate(dataSource);
        MemberRepository memberRepository = new MemberRepository(dataSource, transactionTemplate);

        transactionTemplate.execute(() -> {
            memberRepository.save(new Member("1", 10000));
            memberRepository.update("1", 20000);
        });

        assertThat(memberRepository.findById("1").getMoney()).isEqualTo(20000);
    }

    private PooledDataSource pool(final int size, final long timeoutMillis) throws SQLException {
        DataSource target = ConnectionUtil.getDataSource();

        return new PooledDataSource(() -> {
            Connection connection = target.getConnection();
            physicalConnections.add(connection);
            return connection;
        }, size, timeoutMillis);
    }

    private MemberRepository repository(final TransactionAwareDataSource dataSource) {
        return new MemberRepository(dataSource, new TransactionTemplate(dataSource));
    }
}
