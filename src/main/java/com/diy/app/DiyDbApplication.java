package com.diy.app;

import com.diy.framework.context.ApplicationContext;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * 웹 서버 없이 컨테이너만 띄우는 실행 진입점.
 * 주차가 진행되면서 여기서 확인할 내용이 늘어난다.
 */
public class DiyDbApplication {

    public static void main(final String[] args) throws SQLException {
        final ApplicationContext applicationContext = new ApplicationContext("com.diy");
        applicationContext.initialize();

        DriverManagerDataSource dataSource = new DriverManagerDataSource();

        MemberRepository memberRepository = new MemberRepository(dataSource);

        memberRepository.save(dataSource, new Member("firstman", 10));
        Member memberBeforeUpdate = memberRepository.findById(dataSource, 1L);
        System.out.println(memberBeforeUpdate);

        memberRepository.update(dataSource, 1L, "first_man", 1000);
        Member memberAfterUpdate = memberRepository.findById(dataSource, 1L);
        System.out.println(memberAfterUpdate);

        memberRepository.delete(dataSource, 1L);
//        Member memberAfterDelete = memberRepository.findById(dataSource, 1L);
//        System.out.println(memberAfterDelete);

        System.out.println("컨테이너 초기화 완료");
    }
}
