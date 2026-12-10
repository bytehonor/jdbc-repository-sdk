package com.bytehonor.sdk.repository.jdbc.model;

import com.bytehonor.sdk.framework.lang.constant.ValueKind;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.util.SqlColumnUtils;

/**
 * 模型字段值对象：保存列名、真值与值类型。
 * <p>
 * 值类型取自运行时值的实际类型，且只保留 {@link ValueKind} 一个表示；JDBC 类型码由
 * {@code SqlValueTypes} 在使用处一次性映射。
 * </p>
 *
 * @author lijianqiang
 */
public class ModelField {

    /**
     * 表字段名
     */
    private final String key;

    /**
     * 表字段值（真值）
     */
    private final Object value;

    private final ValueKind kind;

    public ModelField(String key, Object value) {
        Tools.requireNonNull(key, "key");
        Tools.requireNonNull(value, "value");

        this.key = SqlColumnUtils.camelToUnderline(key);
        this.value = value;
        this.kind = ValueKind.ofValue(value);
    }

    public static ModelField of(String key, Object value) {
        Tools.requireNonNull(key, "key");
        Tools.requireNonNull(value, "value");

        return new ModelField(key, value);
    }

    public String getKey() {
        return key;
    }

    public Object getValue() {
        return value;
    }

    public ValueKind getKind() {
        return kind;
    }
}
