package com.diy.framework.jdbc.datasource;

import javax.annotation.Nullable;
import java.sql.ResultSet;
import java.sql.SQLException;

public interface RowMapper<T> {
    @Nullable
    T mapRow(ResultSet rs) throws SQLException;
}
