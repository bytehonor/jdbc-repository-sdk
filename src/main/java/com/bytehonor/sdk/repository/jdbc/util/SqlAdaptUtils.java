package com.bytehonor.sdk.repository.jdbc.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.constant.BaseType;
import com.bytehonor.sdk.framework.lang.core.BooleanKit;
import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.DoubleKit;
import com.bytehonor.sdk.framework.lang.core.IntegerKit;
import com.bytehonor.sdk.framework.lang.core.LongKit;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.constant.SqlValueTypes;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.model.ModelField;

/**
 * Java 类型与 JDBC SQL 类型适配工具。
 *
 * @author lijianqiang
 */
public class SqlAdaptUtils {

    private static final Logger LOG = LoggerFactory.getLogger(SqlAdaptUtils.class);

    private static final Map<Integer, String> SQL_JAVA = new HashMap<Integer, String>();

    private static final Map<String, Integer> JAVA_SQL = new HashMap<String, Integer>();

    static {
        SQL_JAVA.put(SqlValueTypes.STRING, BaseType.STRING);
        SQL_JAVA.put(SqlValueTypes.LONG, BaseType.LONG);
        SQL_JAVA.put(SqlValueTypes.INTEGER, BaseType.INTEGER);
        SQL_JAVA.put(SqlValueTypes.BOOLEAN, BaseType.BOOLEAN);
        SQL_JAVA.put(SqlValueTypes.DOUBLE, BaseType.DOUBLE);

        JAVA_SQL.put(BaseType.STRING, SqlValueTypes.STRING);
        JAVA_SQL.put(BaseType.LONG, SqlValueTypes.LONG);
        JAVA_SQL.put(BaseType.INTEGER, SqlValueTypes.INTEGER);
        JAVA_SQL.put(BaseType.BOOLEAN, SqlValueTypes.BOOLEAN);
        JAVA_SQL.put(BaseType.DOUBLE, SqlValueTypes.DOUBLE);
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
        String javaType = field.getJavaType();
        if (BaseType.STRING.equals(javaType)) {
            ps.setString(idx, field.getValue().toString());
            return;
        }
        if (BaseType.LONG.equals(javaType)) {
            ps.setLong(idx, LongKit.optional(field.getValue().toString(), 0L));
            return;
        }
        if (BaseType.INTEGER.equals(javaType)) {
            ps.setInt(idx, IntegerKit.optional(field.getValue().toString(), 0));
            return;
        }
        if (BaseType.BOOLEAN.equals(javaType)) {
            ps.setBoolean(idx, BooleanKit.optional(field.getValue().toString(), false));
            return;
        }
        if (BaseType.DOUBLE.equals(javaType)) {
            ps.setDouble(idx, DoubleKit.optional(field.getValue().toString(), 0.0));
            return;
        }
        LOG.error("not support, key:{}, value:{}, type:{}", field.getKey(), field.getValue(), javaType);
        throw new JdbcSdkException("not support type");
    }

    public static int toSqlType(String type) {
        Integer val = JAVA_SQL.get(type);
        if (val != null) {
            return val;
        }
        LOG.error("not support type, type:{}", type);
        throw new JdbcSdkException("not support type");
    }

    public static String toJavaType(int type) {
        String val = SQL_JAVA.get(type);
        if (val != null) {
            return val;
        }
        LOG.error("not support type, type:{}", type);
        throw new JdbcSdkException("not support type");
    }

    public static String joinCollection(String type, Object value) {
        Tools.requireNonNull(type, "type");
        Tools.requireNonNull(value, "value");

        boolean enabled = value instanceof Collection;
        if (enabled == false) {
            throw new JdbcSdkException("no collection, class:" + value.getClass().getName());
        }

        if (BaseType.STRING.equals(type)) {
            return CollectionKit.joinSafe((Collection<?>) value);
        }
        if (BaseType.LONG.equals(type)) {
            return CollectionKit.join((Collection<?>) value);
        }
        if (BaseType.INTEGER.equals(type)) {
            return CollectionKit.join((Collection<?>) value);
        }
        if (BaseType.BOOLEAN.equals(type)) {
            return CollectionKit.join((Collection<?>) value);
        }
        if (BaseType.DOUBLE.equals(type)) {
            return CollectionKit.join((Collection<?>) value);
        }

        LOG.error("not support type, type:{}", type);
        throw new JdbcSdkException("not support type:" + type);
    }
}
