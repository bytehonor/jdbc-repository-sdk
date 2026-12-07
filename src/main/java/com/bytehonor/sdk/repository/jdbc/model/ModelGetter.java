package com.bytehonor.sdk.repository.jdbc.model;

import java.util.ArrayList;
import java.util.List;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.framework.lang.function.Getters;
import com.bytehonor.sdk.framework.lang.function.getter.GetBoolean;
import com.bytehonor.sdk.framework.lang.function.getter.GetDouble;
import com.bytehonor.sdk.framework.lang.function.getter.GetInteger;
import com.bytehonor.sdk.framework.lang.function.getter.GetLong;
import com.bytehonor.sdk.framework.lang.function.getter.GetString;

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
        String key = Getters.field(getter);
        fields.add(ModelField.of(key, value));
    }

    public void add(GetLong<T> getter) {
        Long value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String key = Getters.field(getter);
        fields.add(ModelField.of(key, value));
    }

    public void add(GetInteger<T> getter) {
        Integer value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String key = Getters.field(getter);
        fields.add(ModelField.of(key, value));
    }

    public void add(GetBoolean<T> getter) {
        Boolean value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String key = Getters.field(getter);
        fields.add(ModelField.of(key, value));
    }

    public void add(GetDouble<T> getter) {
        Double value = Getters.get(getter, model);
        if (value == null) {
            return;
        }
        String key = Getters.field(getter);
        fields.add(ModelField.of(key, value));
    }

    public T getModel() {
        return model;
    }

    public List<ModelField> getFields() {
        return fields;
    }

}
