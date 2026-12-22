package com.diy.app;

import com.diy.framework.jdbc.datasource.ConnectionPool;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import com.diy.framework.jdbc.template.JdbcTemplate;
import com.diy.framework.jdbc.template.NamedJdbcTemplate;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import static com.diy.common.ConnectionConst.*;
import static org.junit.jupiter.api.Assertions.*;

public class MemberRepositoryTest {

    private final DataSource dataSource = new DriverManagerDataSource(JDBC_URL, JDBC_USER_NAME, JDBC_PASSWORD);
    private final DataSource connectionPool = new ConnectionPool(dataSource, 10, 30000);
    private final JdbcTemplate jdbcTemplate = new JdbcTemplate(connectionPool);
    private final NamedJdbcTemplate namedJdbcTemplate = new NamedJdbcTemplate(jdbcTemplate);
    private final MemberRepository memberRepository = new MemberRepository(namedJdbcTemplate);

    @BeforeEach
    @DisplayName("테이블 초기화")
    public void beforeEach() throws SQLException {
        String runScript = "RUNSCRIPT FROM 'classpath:schema.sql'";
        try (
                Connection connection = dataSource.getConnection();
                PreparedStatement preparedStatement = connection.prepareStatement(runScript);
        ) {
            preparedStatement.execute();
        }
    }

    @Test
    @DisplayName("Member 저장 테스트")
    public void save() throws SQLException {
        //given
        Member member = new Member("MemberA", 10000);
        //when
        memberRepository.save(member);
        //then
        Member findMember = memberRepository.findById(member.getMemberId());
        assertNotNull(findMember);
        assertEquals(member.getMemberId(), findMember.getMemberId());
        assertEquals(member.getMoney(), findMember.getMoney());
    }

    @Test
    @DisplayName("Member 조회 테스트")
    public void findById() throws SQLException {
        //given
        Member member = new Member("MemberA", 10000);
        memberRepository.save(member);
        //when
        Member findMember = memberRepository.findById(member.getMemberId());
        //then
        assertNotNull(findMember);
        assertEquals(member.getMemberId(), findMember.getMemberId());
        assertEquals(member.getMoney(), findMember.getMoney());
    }

    @Test
    @DisplayName("Member 미조회 테스트")
    public void findById_notFound() throws SQLException {
        //given
        Member member = new Member("MemberA", 10000);
        memberRepository.save(member);
        //when
        Member findMember = memberRepository.findById("MemberB");
        //then
        assertNull(findMember);
    }

    @Test
    @DisplayName("Member 업데이트 테스트")
    public void update() throws SQLException {
        //given
        Member member = new Member("MemberA", 10000);
        memberRepository.save(member);
        //when
        memberRepository.update(member.getMemberId(), 20000);
        //then
        Member findMember = memberRepository.findById(member.getMemberId());
        assertNotNull(findMember);
        assertEquals(20000, findMember.getMoney());
    }

    @Test
    @DisplayName("Member 삭제 테스트")
    public void delete() throws SQLException {
        //given
        Member member = new Member("MemberA", 10000);
        memberRepository.save(member);
        //when
        memberRepository.delete(member.getMemberId());
        //then
        assertNull(memberRepository.findById(member.getMemberId()));
    }
}
