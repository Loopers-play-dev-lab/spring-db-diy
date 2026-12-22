package com.diy.framework.jdbc.pool;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceProperties;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PooledDataSourceTest {
    private DataSource pooledDataSource;

    @BeforeEach
    void setUp() throws SQLException {
        DataSourceProperties props = DataSourceProperties.load("application.properties");
        DataSource connectionFactory = new DriverManagerDataSource(props.url(), props.username(), props.password());
        pooledDataSource = new PooledDataSource(connectionFactory, 1, Duration.ofSeconds(1));

        try (Connection connection = connectionFactory.getConnection();
                Statement statement = connection.createStatement()) {
            statement.execute("runscript from 'classpath:/schema.sql'");
        }
    }

    @Test
    void closeInAutoCommitModeReturnsConnectionAndKeepsCommittedWork() throws SQLException {
        Connection connectionA = pooledDataSource.getConnection();
        connectionA.setAutoCommit(true);
        try (Statement statement = connectionA.createStatement()) {
            statement.executeUpdate("insert into member (member_id, money) values ('memberA', 1000)");
        }
        connectionA.close();

        try (Connection connectionB = pooledDataSource.getConnection();
                Statement statement = connectionB.createStatement();
                ResultSet rs = statement.executeQuery("select 1 from member where member_id = 'memberA'")) {
            assertThat(rs.next()).as("committed row visible").isTrue();
        }
    }

    @Test
    void closeRollsBackOpenTransactionAndRestoresAutoCommit() throws SQLException {
        Connection connectionA = pooledDataSource.getConnection();
        connectionA.setAutoCommit(false);
        try (Statement statement = connectionA.createStatement()) {
            statement.executeUpdate("insert into member (member_id, money) values ('memberA', 1000)");
        }
        connectionA.close();

        try (Connection connectionB = pooledDataSource.getConnection()) {
            boolean autoCommit = connectionB.getAutoCommit();
            boolean rowExists;
            try (Statement statement = connectionB.createStatement();
                    ResultSet rs = statement.executeQuery("select 1 from member where member_id = 'memberA'")) {
                rowExists = rs.next();
            }

            assertSoftly(softly -> {
                softly.assertThat(autoCommit).as("autoCommit restored").isTrue();
                softly.assertThat(rowExists).as("uncommitted row visible").isFalse();
            });
        }
    }
}
