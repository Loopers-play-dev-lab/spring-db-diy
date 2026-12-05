package com.diy.app.repository;

import com.diy.app.ConnectionConst;
import com.diy.app.Member;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

import static org.assertj.core.api.Assertions.assertThat;

class MemberRepositoryTest {
  private final MemberRepository repository = new MemberRepository();

  @Test
  void saveAndfindById() throws Exception {
    try (Connection con = newConnection()){
      createMemberTable(con);
      repository.save(con, new Member("memberA",10000));

      Member found = repository.findById(con, "memberA");
      assertThat(found).isNotNull();
      assertThat(found.getMemberId()).isEqualTo("memberA");
      assertThat(found.getMoney()).isEqualTo(10000);
    }
  }
  @Test
  void update() throws Exception {
    try (Connection con = newConnection()) {
      createMemberTable(con);
      repository.save(con, new Member("memberA",10000));
      repository.update(con, "memberA", 20000);

      assertThat(repository.findById(con, "memberA").getMoney()).isEqualTo(20000);

    }
  }

  @Test
  void delete() throws Exception {
    try (Connection con = newConnection()) {
      createMemberTable(con);
      repository.save(con, new Member("memberA",10000));
      repository.delete(con, "memberA");
      assertThat(repository.findById(con, "memberA")).isNull();
    }
  }
  private Connection newConnection() throws Exception {
    return DriverManager.getConnection(
      ConnectionConst.H2_URL,
      ConnectionConst.H2_USERNAME,
      ConnectionConst.H2_PASSWORD

    );
  }
  private void createMemberTable(Connection con) throws Exception {
    try (Statement statement = con.createStatement()) {
      statement.execute("""
         create table member (
             member_id varchar(20) primary key,
             money int not null
         )
      """);
    }
  } 

}