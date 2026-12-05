package com.diy.framework.jdbc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.annotation.Nonnull;
import java.sql.*;

import static com.diy.framework.jdbc.MemberRepository.*;
import static com.diy.framework.jdbc.SimpleConnectionPool.*;

public class CRUDJdbc {

    public static void main(String[] args) throws SQLException {
        new SimpleConnectionPool(10);
        Connection conn = getConnection();
        save(conn);
        findById(conn);
        update(conn);
        findById(conn);
        delete(conn);

        SimpleConnectionPool.returnConnection(conn);
    }


}
