package com.diy.app;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.diy.framework.context.ApplicationContext;

/**
 * 웹 서버 없이 컨테이너만 띄우는 실행 진입점.
 * 주차가 진행되면서 여기서 확인할 내용이 늘어난다.
 */
public class DiyDbApplication {

    public static void main(final String[] args) throws SQLException {
        final ApplicationContext applicationContext = new ApplicationContext("com.diy");
        applicationContext.initialize();

        final String url = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
        final String username = "sa";
        final String password = "";

        Connection connection = null;
        try {
            connection = DriverManager.getConnection(url, username, password);
        }finally {
            if(connection != null){
                connection.close();
            }
        }

    }
}
