package com.diy.app;

import com.diy.framework.context.ApplicationContext;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * 웹 서버 없이 컨테이너만 띄우는 실행 진입점.
 * 주차가 진행되면서 여기서 확인할 내용이 늘어난다.
 */
public class DiyDbApplication {

    public static void main(final String[] args) throws SQLException {
        final ApplicationContext applicationContext = new ApplicationContext("com.diy");
        applicationContext.initialize();

        System.out.println("컨테이너 초기화 완료");

        final String url = "jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
        final String username = "sa";
        final String password = "";

        try (Connection connection = DriverManager.getConnection(url, username, password);) {
            MemberRepository memberRepository = applicationContext.getBean(MemberRepository.class);
            memberRepository.save(connection, new Member("memberA", 100));

            System.out.println(memberRepository.findById(connection, "memberA"));
        }
    }
}
