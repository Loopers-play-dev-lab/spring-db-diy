package com.diy.learningtest.jdbc;

public class ConnectionConst {
  public static final String H2_URL = "jdbc:h2:mem:test;MODE=MySQL;INIT=RUNSCRIPT FROM 'classpath:/schema.sql'";
  public static final String H2_USERNAME = "sa";
  public static final String H2_PASSWORD = "";

  private ConnectionConst() {}
}
