package com.bytehonor.sdk.repository.jdbc.model;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.bytehonor.sdk.framework.lang.bean.function.SetLong;
import com.bytehonor.sdk.framework.lang.constant.BaseType;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;

/**
 * 按 {@link ModelAccessors} 自动回填实体字段的行映射器。
 * <p>
 * 主键用 {@link SetLong} 写回（与手写 {@code setter.add(Entity::setId)} 一致，NULL 读作 0）；
 * 其余列按字段声明类型选择 typed 读取，语义与手写版本逐列相同。{@code brief} 模式跳过 heavy 列。
 * </p>
 *
 * @param <T> 实体类型
 * @author lijianqiang
 */
public class AutoSetterMapper<T> extends ModelSetterMapper<T> {

    private final Class<T> clazz;

    private final ModelAccessors accessors;

    private final SetLong<T> idSetter;

    private final boolean brief;

    AutoSetterMapper(Class<T> clazz, ModelAccessors accessors, SetLong<T> idSetter, boolean brief) {
        this.clazz = clazz;
        this.accessors = accessors;
        this.idSetter = idSetter;
        this.brief = brief;
    }

    @Override
    public ModelSetter<T> create(ResultSet rs) throws SQLException {
        T model = newInstance();
        if (idSetter != null) {
            idSetter.accept(model, rs.getLong(accessors.table().getPrimary()));
        }
        for (ModelAccessors.FieldAccessor accessor : accessors.fields(brief)) {
            accessor.write(model, read(rs, accessor));
        }
        return new ModelSetter<T>(model, rs);
    }

    private T newInstance() {
        try {
            return clazz.getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new JdbcSdkException("cannot instantiate " + clazz.getName(), e);
        }
    }

    private static Object read(ResultSet rs, ModelAccessors.FieldAccessor accessor) throws SQLException {
        String javaType = accessor.type();
        if (BaseType.STRING.equals(javaType)) {
            return rs.getString(accessor.column());
        }
        if (BaseType.LONG.equals(javaType)) {
            return rs.getLong(accessor.column());
        }
        if (BaseType.INTEGER.equals(javaType)) {
            return rs.getInt(accessor.column());
        }
        if (BaseType.BOOLEAN.equals(javaType)) {
            return rs.getBoolean(accessor.column());
        }
        if (BaseType.DOUBLE.equals(javaType)) {
            return rs.getDouble(accessor.column());
        }
        throw new JdbcSdkException("not support type:" + javaType + ", column:" + accessor.column());
    }
}
