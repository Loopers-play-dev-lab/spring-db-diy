package com.diy.framework.jdbc.connection;

public class ConnectionConst {

    public static final String H2_URL = "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1;INIT=RUNSCRIPT FROM 'classpath:schema.sql'";
    public static final String H2_USERNAME = "sa" ;
    public static final String H2_PASSWORD = "";

}
