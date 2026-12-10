package com.bytehonor.sdk.repository.jdbc.constant;

import java.util.EnumMap;
import java.util.Map;

import com.bytehonor.sdk.framework.lang.constant.ValueOperator;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;

/**
 * {@link ValueOperator} 到 SQL 操作符文本的唯一映射点。
 * <p>
 * 比较语义（eq/gt/like…）属 lang 层的领域概念，SQL 文本属渲染层，因此映射放在 jdbc 而不是枚举上：
 * 枚举一旦带上 {@code "="}、{@code ">="} 这类片段，lang 层就隐含了 SQL 依赖。
 * </p>
 * <p>
 * {@code ASC} / {@code DESC} 不在映射内——排序方向由 {@link com.bytehonor.sdk.repository.jdbc.sql.OrderClause}
 * 直接渲染，若误用作过滤条件会立即抛错。
 * </p>
 *
 * @author lijianqiang
 */
public final class OperatorSql {

    private static final Map<ValueOperator, String> MAPPING = new EnumMap<ValueOperator, String>(ValueOperator.class);

    static {
        put(ValueOperator.EQ, "=");
        put(ValueOperator.NEQ, "!=");
        put(ValueOperator.GT, ">");
        put(ValueOperator.EGT, ">=");
        put(ValueOperator.LT, "<");
        put(ValueOperator.ELT, "<=");
        put(ValueOperator.LIKE, "LIKE");
        put(ValueOperator.LIKE_LEFT, "LIKE");
        put(ValueOperator.LIKE_RIGHT, "LIKE");
        put(ValueOperator.BETWEEN, "BETWEEN");
        put(ValueOperator.IN, "IN");
    }

    private OperatorSql() {
    }

    private static void put(ValueOperator operator, String sql) {
        MAPPING.put(operator, sql);
    }

    /**
     * 取操作符的 SQL 文本。
     *
     * @param operator 比较操作符，非空
     * @return SQL 文本
     */
    public static String of(ValueOperator operator) {
        if (operator == null) {
            throw new JdbcSdkException("operator is null");
        }
        String sql = MAPPING.get(operator);
        if (sql == null) {
            throw new JdbcSdkException("no sql for operator: " + operator.code());
        }
        return sql;
    }
}
