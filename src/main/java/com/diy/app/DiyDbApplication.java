package com.diy.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

import com.diy.framework.context.ApplicationContext;
import com.diy.framework.jdbc.DataSource;

/**
 * 웹 서버 없이 컨테이너만 띄우는 실행 진입점.
 * 주차가 진행되면서 여기서 확인할 내용이 늘어난다.
 */
public class DiyDbApplication {

    public static void main(final String[] args) throws SQLException {
        final ApplicationContext applicationContext = new ApplicationContext("com.diy");
        applicationContext.initialize();

        final DataSource dataSource = applicationContext.getBean(DataSource.class);
        Connection connection = null;
        Statement statement = null;
        try {
            connection = dataSource.getConnection();
            statement = connection.createStatement();
            statement.execute("create table member (member_id varchar(20) primary key, money int not null default 0)");
        }finally {
            if (statement != null) {
                statement.close();
            }
            if (connection != null) {
                connection.close();
            }
        }
        final MemberRepository memberRepository = applicationContext.getBean(MemberRepository.class);
        memberRepository.save(new Member("memberA",10000));
        Member foundMember =  memberRepository.findById("memberA");
        System.out.println("foundMember: " + foundMember);
    }
}
