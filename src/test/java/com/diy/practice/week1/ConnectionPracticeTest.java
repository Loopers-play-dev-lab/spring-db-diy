package com.diy.practice.week1;

import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import static com.diy.practice.week1.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;

public class ConnectionPracticeTest {

    private final DataSource dataSource = new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);

    @BeforeEach
    void setUp() throws Exception {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
        }
    }

    @Test
    void insertAndFind() throws Exception {
        // given
        String memberId = "memberA";
        long money = 10_000;

         try (Connection connection = dataSource.getConnection()) {
            // when
            try (PreparedStatement ps = connection.prepareStatement(
                    "insert into member(member_id, money) values (?, ?)")) {
                ps.setString(1, memberId);
                ps.setLong(2, money);
                
                ps.execute();
            }

            // then
            try (PreparedStatement ps = connection.prepareStatement(
                    "select money from member where member_id = ?")) {
                ps.setString(1, memberId);

                try (ResultSet resultSet = ps.executeQuery()) {
                    assertThat(resultSet.next()).isTrue();
                    assertThat(resultSet.getLong(1)).isEqualTo(money);
                }
            }
        }
    }
}
