package com.diy.common;

public class ConnectionConst {
    public static final String JDBC_URL_INIT = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
    public static final String JDBC_URL = "jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1";
    public static final String JDBC_USER_NAME = "sa";
    public static final String JDBC_PASSWORD = "";
}
