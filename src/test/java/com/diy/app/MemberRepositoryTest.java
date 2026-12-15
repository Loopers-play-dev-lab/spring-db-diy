package com.diy.app;

import com.diy.framework.jdbc.DataSource;
import com.diy.framework.jdbc.JdbcTemplate;
import com.diy.framework.jdbc.NamedParameterJdbcTemplate;
import org.junit.jupiter.api.Test;

import java.sql.*;

import static org.assertj.core.api.Assertions.assertThat;

public class MemberRepositoryTest {
    @Test
    void memberRepositoryTest() throws SQLException {
        DataSource dataSource = new DataSourceConfig().dataSource();
        
        Connection con = null;
        PreparedStatement query = null;

        // 0.테이블 생성
        try {
            con = dataSource.getConnection();

            query = con.prepareStatement("drop table if exists member;");
            query.executeUpdate();
            query.close();

            query = con.prepareStatement("create table member\n" +
                    "(\n" +
                    "    member_id varchar(20) not null,\n" +
                    "    money     int         not null default 0,\n" +
                    "    primary key (member_id)\n" +
                    ");");
            query.executeUpdate();
            query.close();
        } finally {
            if (query != null) {
                try {
                    query.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
            if (con != null) {
                try {
                    con.close();
                } catch (Exception e){
                    e.printStackTrace();
                }
            }
        }

        // jdbc
//        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);

        // namedParameterJdbc
        NamedParameterJdbcTemplate jdbcTemplate = new NamedParameterJdbcTemplate(dataSource);
        MemberRepository repository = new MemberRepository(jdbcTemplate);
        Member member = new Member("memberA", 10000);

        // 1. save
        repository.save(member);
        Member foundMember = repository.findById(member.getMemberId());
        assertThat(foundMember).isNotNull();
        assertThat(foundMember.getMemberId()).isEqualTo("memberA");
        assertThat(foundMember.getMoney()).isEqualTo(10000);

        // 2. update
        member.setMoney(20000);
        repository.update(member);
        Member updatedMember = repository.findById(member.getMemberId());
        assertThat(updatedMember).isNotNull();
        assertThat(updatedMember.getMoney()).isEqualTo(20000);

        // 3. delete
        repository.delete(member);
        Member deletedMember = repository.findById(member.getMemberId());
        assertThat(deletedMember).isNull();
    }
}
