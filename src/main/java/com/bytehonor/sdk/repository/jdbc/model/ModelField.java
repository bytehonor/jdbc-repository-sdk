package com.bytehonor.sdk.repository.jdbc.model;

import com.bytehonor.sdk.framework.lang.constant.ValueKind;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.util.SqlColumnUtils;

/**
 * 模型字段值对象：保存列名、真值与值类型。
 * <p>
 * 入参 {@code field} 为实体成员名，允许驼峰或下划线，构造时统一规范化为列名（{@link #getColumn()}）。
 * 值类型取自运行时值的实际类型，且只保留 {@link ValueKind} 一个表示；JDBC 类型码由
 * {@code SqlValueTypes} 在使用处一次性映射。
 * </p>
 *
 * @author lijianqiang
 */
public class ModelField {

    /**
     * 表字段名（下划线形式）
     */
    private final String column;

    /**
     * 表字段值（真值）
     */
    private final Object value;

    private final ValueKind kind;

    /**
     * @param field 实体成员名，驼峰或下划线均可
     * @param value 真值
     */
    public ModelField(String field, Object value) {
        Tools.requireNonNull(field, "field");
        Tools.requireNonNull(value, "value");

        this.column = SqlColumnUtils.camelToUnderline(field);
        this.value = value;
        this.kind = ValueKind.ofValue(value);
    }

    /**
     * @param field 实体成员名，驼峰或下划线均可
     * @param value 真值
     * @return 字段值对象
     */
    public static ModelField of(String field, Object value) {
        Tools.requireNonNull(field, "field");
        Tools.requireNonNull(value, "value");

        return new ModelField(field, value);
    }

    public String getColumn() {
        return column;
    }

    public Object getValue() {
        return value;
    }

    public ValueKind getKind() {
        return kind;
    }
}
