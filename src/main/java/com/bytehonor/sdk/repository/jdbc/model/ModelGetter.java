package com.bytehonor.sdk.repository.jdbc.model;

import java.util.ArrayList;
import java.util.List;

import com.bytehonor.sdk.framework.lang.bean.Getters;
import com.bytehonor.sdk.framework.lang.bean.function.GetBoolean;
import com.bytehonor.sdk.framework.lang.bean.function.GetDouble;
import com.bytehonor.sdk.framework.lang.bean.function.GetInteger;
import com.bytehonor.sdk.framework.lang.bean.function.GetLong;
import com.bytehonor.sdk.framework.lang.bean.function.GetString;
import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * 模型字段提取器，把 getter 表达式转换为待持久化字段集合。
 *
 * @author lijianqiang
 */
public class ModelGetter<T> {

    private final T model;

    private final List<ModelField> fields;

    public ModelGetter(T model) {
        Tools.requireNonNull(model, "model");

        this.model = model;
        this.fields = new ArrayList<ModelField>();
    }

    public static <T> ModelGetter<T> of(T model) {
        Tools.requireNonNull(model, "model");

        return new ModelGetter<T>(model);
    }

    public void add(GetString<T> getter) {
        String value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String camel = Getters.field(getter);
        fields.add(ModelField.of(camel, value));
    }

    public void add(GetLong<T> getter) {
        Long value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String camel = Getters.field(getter);
        fields.add(ModelField.of(camel, value));
    }

    public void add(GetInteger<T> getter) {
        Integer value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String camel = Getters.field(getter);
        fields.add(ModelField.of(camel, value));
    }

    public void add(GetBoolean<T> getter) {
        Boolean value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String camel = Getters.field(getter);
        fields.add(ModelField.of(camel, value));
    }

    public void add(GetDouble<T> getter) {
        Double value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String camel = Getters.field(getter);
        fields.add(ModelField.of(camel, value));
    }

    /**
     * 直接登记字段值（列名 + 值），供 {@link AutoGetterMapper} 这类无 lambda 的调用方使用。
     *
     * @param column 列名，下划线形式
     * @param value  非空字段值
     */
    public void add(String column, Object value) {
        if (value == null) {
            return;
        }
        fields.add(ModelField.of(column, value));
    }

    public T getModel() {
        return model;
    }

    public List<ModelField> getFields() {
        return fields;
    }

}
