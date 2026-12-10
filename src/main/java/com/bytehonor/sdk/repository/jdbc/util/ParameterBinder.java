package com.bytehonor.sdk.repository.jdbc.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.constant.ValueKind;
import com.bytehonor.sdk.framework.lang.core.BooleanKit;
import com.bytehonor.sdk.framework.lang.core.DoubleKit;
import com.bytehonor.sdk.framework.lang.core.IntegerKit;
import com.bytehonor.sdk.framework.lang.core.LongKit;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.model.ModelField;

/**
 * 写入路径的 JDBC 参数绑定工具。
 * <p>
 * 查询路径的 {@code ValueKind -> java.sql.Types} 映射在 {@code SqlValueTypes}；本类只负责把
 * {@link ModelField} 绑到 {@link PreparedStatement}，不承担类型表示之间的互转。
 * </p>
 *
 * @author lijianqiang
 */
public class ParameterBinder {

    private static final Logger LOG = LoggerFactory.getLogger(ParameterBinder.class);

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
        ValueKind kind = field.getKind();
        switch (kind) {
            case STRING:
                ps.setString(idx, field.getValue().toString());
                return;
            case LONG:
                ps.setLong(idx, longOf(field));
                return;
            case INTEGER:
                ps.setInt(idx, integerOf(field));
                return;
            case BOOLEAN:
                ps.setBoolean(idx, boolOf(field));
                return;
            case DOUBLE:
                ps.setDouble(idx, doubleOf(field));
                return;
            default:
                LOG.error("not support, key:{}, value:{}, type:{}", field.getColumn(), field.getValue(), kind.code());
                throw new JdbcSdkException("not support type: " + kind.code());
        }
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
        LOG.error("not {}, key:{}, value:{}", baseType, field.getColumn(), field.getValue());
        return new JdbcSdkException("not " + baseType + ", key:" + field.getColumn() + ", value:" + field.getValue(), e);
    }
}
