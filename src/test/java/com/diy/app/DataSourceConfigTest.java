package com.diy.app;

import com.diy.framework.context.ApplicationContext;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.DriverManagerDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

class DataSourceConfigTest {

    private ApplicationContext applicationContext;

    @BeforeEach
    void setUp() throws SQLException {
        applicationContext = new ApplicationContext("com.diy.app");
        applicationContext.initialize();

        try (Connection conn = applicationContext.getBean(DataSource.class).getConnection();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate("DROP TABLE IF EXISTS member");
            stmt.executeUpdate("CREATE TABLE member ("
                    + "member_id VARCHAR(20) NOT NULL, "
                    + "money INT NOT NULL, "
                    + "PRIMARY KEY (member_id))");
        }
    }

    @Test
    void dataSourceIsRegisteredAsInterfaceType() {
        DataSource dataSource = applicationContext.getBean(DataSource.class);

        assertThat(dataSource).isInstanceOf(DriverManagerDataSource.class);
    }

    @Test
    void repositoryFromContainerWorks() throws SQLException {
        MemberRepository repository = applicationContext.getBean(MemberRepository.class);

        repository.save(new Member("memberA", 10000));

        assertThat(repository.findById("memberA").getMoney()).isEqualTo(10000);
    }
}
