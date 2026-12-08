package com.bytehonor.sdk.repository.jdbc.model;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.util.SqlColumnUtils;

/**
 * 模型字段值对象，保存列名、列值与 Java 类型。
 *
 * @author lijianqiang
 */
public class ModelField {

    /**
     * 表字段名
     */
    private final String key;

    /**
     * 表字段值
     */
    private final Object value;

    /**
     * 值类型, String Long 等
     */
    private final String baseType;

    public ModelField(String key, Object value) {
        Tools.requireNonNull(key, "key");
        Tools.requireNonNull(value, "value");

        this.key = SqlColumnUtils.camelToUnderline(key);
        this.value = value;
        this.baseType = value.getClass().getName();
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

    public String getBaseType() {
        return baseType;
    }

}
