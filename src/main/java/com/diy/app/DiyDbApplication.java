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

        final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
        final String username = "sa";
        final String password = "";

        Connection con = DriverManager.getConnection(url, username, password);
        System.out.println("con = " + con.toString());
        con.close();
        System.out.println("con closed = " + con.isClosed());

    }
}
