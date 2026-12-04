package com.diy.learningtest.jdbc;

public class ConnectionProperties {
    public static final String H2_URL = "jdbc:h2:mem:test;MODE=MySQL;DB_CLOSE_DELAY=-1";
    public static final String H2_USERNAME = "sa";
    public static final String H2_PASSWORD = "";

    private ConnectionProperties() {}
}
