package com.diy.app.repository;

import com.diy.app.domain.Member;
import com.diy.framework.jdbc.TestSchema;
import com.diy.framework.jdbc.core.JdbcTemplate;
import com.diy.framework.jdbc.core.NamedParameterJdbcTemplate;
import com.diy.framework.jdbc.datasource.DataSource;
import com.diy.framework.jdbc.datasource.DriverManagerDataSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.sql.SQLException;
import java.util.NoSuchElementException;

import static com.diy.framework.jdbc.TestDbConst.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MemberRepositoryTest {

    private MemberRepository repository;

    @BeforeEach
    void setUp() throws SQLException {
        DataSource dataSource = new DriverManagerDataSource(H2_URL, H2_USERNAME, H2_PASSWORD);
        repository = new MemberRepository(new NamedParameterJdbcTemplate(new JdbcTemplate(dataSource)));

        TestSchema.reset(dataSource);
    }

    @Test
    @DisplayName("member 저장, 조회, 수정, 삭제")
    void crud() {
        Member member = new Member("memberA", 10000);

        // save
        Member saveMember = repository.save(member);

        assertThat(saveMember.getMemberId()).isEqualTo(member.getMemberId());
        assertThat(saveMember.getMoney()).isEqualTo(member.getMoney());

        // read
        Member readMember = repository.findByMemberId(member.getMemberId());
        assertThat(readMember.getMemberId()).isEqualTo(member.getMemberId());
        assertThat(readMember.getMoney()).isEqualTo(member.getMoney());

        // update (money: 10000 -> 5000)
        repository.update(member.getMemberId(), 5000);
        Member updateMember = repository.findByMemberId(member.getMemberId());
        assertThat(updateMember.getMemberId()).isEqualTo(member.getMemberId());
        assertThat(updateMember.getMoney()).isEqualTo(5000);

        // delete
        repository.delete(member.getMemberId());
        assertThatThrownBy(() -> repository.findByMemberId(member.getMemberId()))
                .isInstanceOf(NoSuchElementException.class);
    }

}