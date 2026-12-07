package com.diy.app;

import com.diy.app.repository.MemberRepository;
import com.diy.framework.context.ApplicationContext;
import com.diy.framework.jdbc.connection.DriverManagerDataSource;

import java.sql.*;
import java.util.*;
import java.util.concurrent.Executor;

/**
 * 웹 서버 없이 컨테이너만 띄우는 실행 진입점.
 * 주차가 진행되면서 여기서 확인할 내용이 늘어난다.
 */
public class DiyDbApplication {



    public static void main(final String[] args) throws SQLException {
        final ApplicationContext applicationContext = new ApplicationContext("com.diy");
        applicationContext.initialize();

        System.out.println("컨테이너 초기화 완료");

        DriverManagerDataSource driverManagerDataSource = new DriverManagerDataSource();
        MemberRepository memberRepository = applicationContext.getBean(MemberRepository.class);

        Connection con = null;
        try {
            con = driverManagerDataSource.getConnection();
            Member member = new Member("memberA",10000);
            memberRepository.save(member);

        } finally {
          if(con != null){
              con.close();
          }
        }
    }



}




