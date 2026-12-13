package com.diy.app.repository;

import com.diy.app.Member;
import com.diy.framework.jdbc.DataSource;
import com.diy.framework.context.ApplicationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {
  private MemberRepository repository;
  private DataSource dataSource;

  @BeforeEach
  void setUp() throws Exception {
    ApplicationContext context = new ApplicationContext("com.diy.app", "com.diy.framework.jdbc");
    context.initialize();
    repository = context.getBean(MemberRepository.class);
    dataSource = context.getBean(DataSource.class);

    try (Connection con = dataSource.getConnection(); Statement stmt = con.createStatement()){
      stmt.execute("drop table if exists member");
      stmt.execute("""
         create table member (
              member_id varchar(20) primary key,
              money int not null
         )
      """);
    }
  }

  @Test
  void saveAndfindById() throws Exception {
     repository.save(new Member("memberA",10000));

     Member found = repository.findById("memberA");
     assertThat(found).isNotNull();
     assertThat(found.getMemberId()).isEqualTo("memberA");
     assertThat(found.getMoney()).isEqualTo(10000);
  }
  @Test
  void update() throws Exception {
     repository.save(new Member("memberA",10000));
     repository.update("memberA", 20000);

     assertThat(repository.findById("memberA").getMoney()).isEqualTo(20000);
  }

  @Test
  void delete() throws Exception {
    repository.save(new Member("memberA",10000));
    repository.delete("memberA");
    assertThat(repository.findById("memberA")).isNull();
  }

}
