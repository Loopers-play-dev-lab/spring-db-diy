package com.diy.app;

import com.diy.framework.context.ApplicationContext;
import com.diy.framework.context.ConnectionConst;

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


        Connection connection = null;
        try {
            connection = DriverManager.getConnection(ConnectionConst.H2_URL, ConnectionConst.H2_USERNAME, ConnectionConst.H2_PASSWORD);
        } catch (SQLException e) {
            throw new IllegalStateException("DB 연결 실패: " + ConnectionConst.H2_URL, e);
        } finally {
            if (connection != null) {
                connection.close();
            }
        }
    }
}
