package com.bytehonor.sdk.repository.jdbc.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.constant.BaseType;
import com.bytehonor.sdk.framework.lang.core.BooleanKit;
import com.bytehonor.sdk.framework.lang.core.DoubleKit;
import com.bytehonor.sdk.framework.lang.core.IntegerKit;
import com.bytehonor.sdk.framework.lang.core.LongKit;
import com.bytehonor.sdk.repository.jdbc.constant.SqlValueType;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.model.ModelField;

/**
 * Java 类型与 JDBC SQL 类型适配工具。
 *
 * @author lijianqiang
 */
public class SqlTypeAdapter {

    private static final Logger LOG = LoggerFactory.getLogger(SqlTypeAdapter.class);

    private static final Map<Integer, String> SQL_TO_BASE = new HashMap<Integer, String>();

    private static final Map<String, Integer> BASE_TO_SQL = new HashMap<String, Integer>();

    static {
        SQL_TO_BASE.put(SqlValueType.STRING, BaseType.STRING);
        SQL_TO_BASE.put(SqlValueType.LONG, BaseType.LONG);
        SQL_TO_BASE.put(SqlValueType.INTEGER, BaseType.INTEGER);
        SQL_TO_BASE.put(SqlValueType.BOOLEAN, BaseType.BOOLEAN);
        SQL_TO_BASE.put(SqlValueType.DOUBLE, BaseType.DOUBLE);

        BASE_TO_SQL.put(BaseType.STRING, SqlValueType.STRING);
        BASE_TO_SQL.put(BaseType.LONG, SqlValueType.LONG);
        BASE_TO_SQL.put(BaseType.INTEGER, SqlValueType.INTEGER);
        BASE_TO_SQL.put(BaseType.BOOLEAN, SqlValueType.BOOLEAN);
        BASE_TO_SQL.put(BaseType.DOUBLE, SqlValueType.DOUBLE);
    }

    /**
     * 根据字段列表创建 PreparedStatement，并开启自增主键回填能力。
     */
    public static PreparedStatement make(String sql, List<ModelField> fields, Connection connection)
            throws SQLException {
        PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
        int idx = 1;
        for (ModelField field : fields) {
            set(ps, idx, field);
            idx++;
        }
        return ps;
    }

    private static void set(PreparedStatement ps, int idx, ModelField field) throws SQLException {
        String baseType = field.getBaseType();
        if (BaseType.STRING.equals(baseType)) {
            ps.setString(idx, field.getValue().toString());
            return;
        }
        if (BaseType.LONG.equals(baseType)) {
            ps.setLong(idx, longOf(field));
            return;
        }
        if (BaseType.INTEGER.equals(baseType)) {
            ps.setInt(idx, integerOf(field));
            return;
        }
        if (BaseType.BOOLEAN.equals(baseType)) {
            ps.setBoolean(idx, boolOf(field));
            return;
        }
        if (BaseType.DOUBLE.equals(baseType)) {
            ps.setDouble(idx, doubleOf(field));
            return;
        }
        LOG.error("not support, key:{}, value:{}, type:{}", field.getKey(), field.getValue(), baseType);
        throw new JdbcSdkException("not support type");
    }

    /**
     * 解析失败即抛错：写库路径不接受「按默认值兜底」，否则类型不符会把 0 / false 静默写入。
     */
    private static long longOf(ModelField field) {
        try {
            return LongKit.parse(field.getValue().toString());
        } catch (IllegalArgumentException e) {
            throw notValue(field, "LONG", e);
        }
    }

    private static int integerOf(ModelField field) {
        try {
            return IntegerKit.parse(field.getValue().toString());
        } catch (IllegalArgumentException e) {
            throw notValue(field, "INTEGER", e);
        }
    }

    private static double doubleOf(ModelField field) {
        try {
            return DoubleKit.parse(field.getValue().toString());
        } catch (IllegalArgumentException e) {
            throw notValue(field, "DOUBLE", e);
        }
    }

    private static boolean boolOf(ModelField field) {
        try {
            return BooleanKit.require(field.getValue().toString());
        } catch (IllegalArgumentException e) {
            throw notValue(field, "BOOLEAN", e);
        }
    }

    private static JdbcSdkException notValue(ModelField field, String baseType, IllegalArgumentException e) {
        LOG.error("not {}, key:{}, value:{}", baseType, field.getKey(), field.getValue());
        return new JdbcSdkException("not " + baseType + ", key:" + field.getKey() + ", value:" + field.getValue(), e);
    }

    public static int toSqlType(String baseType) {
        Integer val = BASE_TO_SQL.get(baseType);
        if (val != null) {
            return val;
        }
        LOG.error("not support type, type:{}", baseType);
        throw new JdbcSdkException("not support type");
    }

    public static String toBaseType(int sqlType) {
        String val = SQL_TO_BASE.get(sqlType);
        if (val != null) {
            return val;
        }
        LOG.error("not support type, type:{}", sqlType);
        throw new JdbcSdkException("not support type");
    }

}
