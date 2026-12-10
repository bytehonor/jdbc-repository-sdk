package com.bytehonor.sdk.repository.jdbc.constant;

import java.sql.Types;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import com.bytehonor.sdk.framework.lang.constant.ValueKind;

/**
 * {@link ValueKind} 到 JDBC 类型的唯一映射点。
 * <p>
 * 类型在 lang 层已收敛为 {@link ValueKind} 一个表示，本类只负责把它翻译成
 * {@code java.sql.Types} 常量，供 {@code JdbcTemplate} 绑定参数。反向映射只用于日志与错误信息。
 * </p>
 *
 * @author lijianqiang
 */
public final class SqlValueTypes {

    private static final Map<ValueKind, Integer> KIND_TO_SQL = new EnumMap<ValueKind, Integer>(ValueKind.class);

    private static final Map<Integer, ValueKind> SQL_TO_KIND = new HashMap<Integer, ValueKind>();

    static {
        put(ValueKind.STRING, Types.VARCHAR);
        put(ValueKind.LONG, Types.BIGINT);
        put(ValueKind.INTEGER, Types.INTEGER);
        put(ValueKind.BOOLEAN, Types.BOOLEAN);
        put(ValueKind.DOUBLE, Types.DOUBLE);
    }

    private SqlValueTypes() {
    }

    private static void put(ValueKind kind, int sqlType) {
        KIND_TO_SQL.put(kind, sqlType);
        SQL_TO_KIND.put(sqlType, kind);
    }

    /**
     * 值类型转 JDBC 类型码。
     *
     * @param kind 值类型，非空
     * @return JDBC 类型码
     */
    public static int of(ValueKind kind) {
        if (kind == null) {
            throw new IllegalArgumentException("value kind is null");
        }
        Integer sqlType = KIND_TO_SQL.get(kind);
        if (sqlType == null) {
            throw new IllegalArgumentException("unsupported value kind: " + kind.code());
        }
        return sqlType;
    }

    /**
     * JDBC 类型码转值类型，仅用于日志与错误提示。
     *
     * @param sqlType JDBC 类型码
     * @return 值类型
     */
    public static ValueKind ofKind(int sqlType) {
        ValueKind kind = SQL_TO_KIND.get(sqlType);
        if (kind == null) {
            throw new IllegalArgumentException("unsupported sql type: " + sqlType);
        }
        return kind;
    }

    /**
     * JDBC 类型码的可读名，避免日志处再各自判断。
     *
     * @param sqlType JDBC 类型码
     * @return 小写类型名，未登记时返回类型码文本
     */
    public static String nameOf(int sqlType) {
        ValueKind kind = SQL_TO_KIND.get(sqlType);
        return kind != null ? kind.code() : "unknown(" + sqlType + ")";
    }
}
