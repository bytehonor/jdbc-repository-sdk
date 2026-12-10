package com.bytehonor.sdk.repository.jdbc.model;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.function.Supplier;

import com.bytehonor.sdk.framework.lang.bean.Setters;
import com.bytehonor.sdk.framework.lang.bean.function.SetBoolean;
import com.bytehonor.sdk.framework.lang.bean.function.SetDouble;
import com.bytehonor.sdk.framework.lang.bean.function.SetInteger;
import com.bytehonor.sdk.framework.lang.bean.function.SetLong;
import com.bytehonor.sdk.framework.lang.bean.function.SetString;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.util.ResultSetReader;

/**
 * 模型字段回填器，把 ResultSet 列值写回模型对象。
 *
 * @author lijianqiang
 */
public class ModelSetter<T> {

    private final T model;

    private final ResultSet rs;

    public ModelSetter(T model, ResultSet rs) {
        Tools.requireNonNull(model, "model");

        this.model = model;
        this.rs = rs;
    }

    public static <T> ModelSetter<T> of(Supplier<T> sp, ResultSet rs) {
        return new ModelSetter<T>(sp.get(), rs);
    }

    public ModelSetter<T> add(SetString<T> setter) throws SQLException {
        String field = Setters.field(setter);
        String val = ResultSetReader.string(rs, field);
        setter.accept(model, val);

        return this;
    }

    public ModelSetter<T> add(SetLong<T> setter) throws SQLException {
        String field = Setters.field(setter);
        Long val = ResultSetReader.longer(rs, field);
        setter.accept(model, val);

        return this;
    }

    public ModelSetter<T> add(SetInteger<T> setter) throws SQLException {
        String field = Setters.field(setter);
        Integer val = ResultSetReader.integer(rs, field);
        setter.accept(model, val);

        return this;
    }

    public ModelSetter<T> add(SetBoolean<T> setter) throws SQLException {
        String field = Setters.field(setter);
        Boolean val = ResultSetReader.bool(rs, field);
        setter.accept(model, val);

        return this;
    }

    public ModelSetter<T> add(SetDouble<T> setter) throws SQLException {
        String field = Setters.field(setter);
        Double val = ResultSetReader.doubler(rs, field);
        setter.accept(model, val);

        return this;
    }

    public T model() {
        return model;
    }
}
