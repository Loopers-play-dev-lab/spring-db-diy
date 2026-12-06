package com.diy.app.repository;

import com.diy.app.Member;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.NoSuchElementException;

import static com.diy.framework.jdbc.ConnectionConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberRepositoryTest {

    MemberRepository repository = new MemberRepository();
//    MemberRepository2 repository = new MemberRepository2();

    @BeforeEach
    void setUp() throws SQLException {
        Connection con = DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
        Statement stmt = con.createStatement();
        stmt.execute("RUNSCRIPT FROM 'classpath:schema.sql'");
    }

    @Test
    @DisplayName("member 저장, 조회, 수정, 삭제")
    void crud() throws SQLException {
        Member member = new Member("memberA", 10000);

        // save
        Member saveMember = repository.save(getConnection(), member);

        assertThat(saveMember.getMemberId()).isEqualTo(member.getMemberId());
        assertThat(saveMember.getMoney()).isEqualTo(member.getMoney());

        // read
        Member readMember = repository.findByMemberId(getConnection(), member.getMemberId());
        assertThat(readMember.getMemberId()).isEqualTo(member.getMemberId());
        assertThat(readMember.getMoney()).isEqualTo(member.getMoney());

        // update (money: 10000 -> 5000)
        repository.update(getConnection(), member.getMemberId(), 5000);
        Member updateMember = repository.findByMemberId(getConnection(), member.getMemberId());
        assertThat(updateMember.getMemberId()).isEqualTo(member.getMemberId());
        assertThat(updateMember.getMoney()).isEqualTo(5000);

        // delete
        repository.delete(getConnection(), member.getMemberId());
        assertThatThrownBy(() -> repository.findByMemberId(getConnection(), member.getMemberId()))
                .isInstanceOf(NoSuchElementException.class);
    }

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(H2_URL, H2_USERNAME, H2_PASSWORD);
    }

}