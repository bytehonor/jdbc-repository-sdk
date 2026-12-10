package com.bytehonor.sdk.repository.jdbc.util;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * ResultSet 读取工具，统一做列名驼峰转下划线。
 *
 * @author lijianqiang
 */
public class ResultSetReader {

    public static String string(ResultSet rs, String column) throws SQLException {
        return rs.getString(column(column));
    }

    public static long longer(ResultSet rs, String column) throws SQLException {
        return rs.getLong(column(column));
    }

    public static int integer(ResultSet rs, String column) throws SQLException {
        return rs.getInt(column(column));
    }

    public static boolean bool(ResultSet rs, String column) throws SQLException {
        return rs.getBoolean(column(column));
    }

    public static double doubler(ResultSet rs, String column) throws SQLException {
        return rs.getDouble(column(column));
    }

    private static String column(String column) {
        Tools.requireNonNull(column, "column");

        return SqlColumnUtils.camelToUnderline(column);
    }
}
