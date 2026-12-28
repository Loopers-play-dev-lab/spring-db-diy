package com.diy.app;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;

import com.diy.framework.dao.DataAccessException;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DataSourceProperties;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.jdbc.pool.PooledDataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class NamedParameterJdbcMemberRepositoryTest {
    private NamedParameterJdbcMemberRepository memberRepository;

    @BeforeEach
    void setUp() throws SQLException {
        DataSourceProperties props = DataSourceProperties.load("application.properties");
        DataSource connectionFactory = new DriverManagerDataSource(props.url(), props.username(), props.password());
        PooledDataSource dataSource = new PooledDataSource(connectionFactory, 5, Duration.ofSeconds(10));
        NamedParameterJdbcTemplate jdbcTemplate = new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource));
        memberRepository = new NamedParameterJdbcMemberRepository(jdbcTemplate);
        try (Connection connection = connectionFactory.getConnection();
                Statement statement = connection.createStatement()) {
            statement.execute("runscript from 'classpath:/schema.sql'");
        }
    }

    @Test
    void save() {
        String memberId = "memberA";
        int money = 1000;
        assertThat(memberRepository.findById(memberId)).isNotPresent();

        Member member = new Member(memberId, money);
        Member savedMember = memberRepository.save(member);

        assertThat(savedMember).isNotNull();
        assertThat(savedMember.getMemberId()).isEqualTo(memberId);
        assertThat(savedMember.getMoney()).isEqualTo(money);

        var found = memberRepository.findById(memberId);
        assertThat(found).hasValueSatisfying(m -> {
            assertThat(m.getMemberId()).isEqualTo(memberId);
            assertThat(m.getMoney()).isEqualTo(money);
        });
    }

    @Test
    void saveFailsOnDuplicateId() {
        memberRepository.save(new Member("memberA", 1000));

        assertThatExceptionOfType(DataAccessException.class)
                .isThrownBy(() -> memberRepository.save(new Member("memberA", 2000)))
                .withCauseInstanceOf(SQLException.class);
    }

    @Test
    void findAll() {
        assertThat(memberRepository.findAll()).isEmpty();

        Member memberA = new Member("memberA", 1000);
        memberRepository.save(memberA);
        Member memberB = new Member("memberB", 2000);
        memberRepository.save(memberB);

        assertThat(memberRepository.findAll())
                .usingRecursiveFieldByFieldElementComparator()
                .containsExactlyInAnyOrder(memberA, memberB);
    }

    @Test
    void findById() {
        String memberId = "memberA";
        Member member = new Member(memberId, 1000);
        memberRepository.save(member);

        var found = memberRepository.findById(memberId);

        assertThat(found).hasValueSatisfying(m -> {
            assertThat(m.getMemberId()).isEqualTo(memberId);
            assertThat(m.getMoney()).isEqualTo(1000);
        });

        assertThat(memberRepository.findById("noOne")).isNotPresent();
    }

    @Test
    void update() {
        String memberIdA = "memberA";
        Member memberA = new Member(memberIdA, 1000);
        memberRepository.save(memberA);

        String memberIdB = "memberB";
        Member memberB = new Member(memberIdB, 2000);
        memberRepository.save(memberB);

        memberA.setMoney(3000);
        memberRepository.update(memberA);

        assertThat(memberRepository.findById(memberIdA))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(3000));
        assertThat(memberRepository.findById(memberIdB))
                .hasValueSatisfying(m -> assertThat(m.getMoney()).isEqualTo(2000));
    }

    @Test
    void updateThrowsWhenMemberDoesNotExist() {
        Member noOne = new Member("does-not-exist", 1000);
        assertThatExceptionOfType(DataAccessException.class)
                .isThrownBy(() -> memberRepository.update(noOne))
                .withNoCause();
    }

    @Test
    void delete() {
        String memberIdA = "memberA";
        Member memberA = new Member(memberIdA, 1000);
        memberRepository.save(memberA);

        String memberIdB = "memberB";
        Member memberB = new Member(memberIdB, 2000);
        memberRepository.save(memberB);

        memberRepository.delete(memberIdA);

        assertThat(memberRepository.findById(memberIdA)).isNotPresent();
        assertThat(memberRepository.findById(memberIdB)).isPresent();
    }

    @Test
    void deleteNonExistingDoesNotThrow() {
        assertThatCode(() -> memberRepository.delete("noOne")).doesNotThrowAnyException();
    }
}
