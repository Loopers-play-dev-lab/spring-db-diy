package com.diy.framework.jdbc;

import com.diy.framework.context.annotation.Bean;
import com.diy.framework.context.annotation.Component;

/**
 * DI 컨테이너에 DataSource 빈을 등록한다.
 * 접속 정보는 설정 파일 없이 코드에 직접 둔다.
 */
@Component
public class DataSourceConfig {

    private static final String URL =
            "jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
    private static final String USERNAME = "sa";
    private static final String PASSWORD = "";

    @Bean
    public DataSource dataSource() {
        return new DriverManagerDataSource(URL, USERNAME, PASSWORD);
    }
}
