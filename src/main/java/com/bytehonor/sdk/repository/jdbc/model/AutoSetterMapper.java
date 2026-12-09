package com.bytehonor.sdk.repository.jdbc.model;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.bytehonor.sdk.framework.lang.constant.BaseType;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;

/**
 * 按 {@link ModelAccessors} 自动回填实体字段的行映射器。
 * <p>
 * 主键用 {@link ModelPrimary} 写回（与手写 {@code setter.add(Entity::setId)} 一致，NULL 读作 0）；
 * 其余列按字段声明类型选择 typed 读取，语义与手写版本逐列相同。{@code brief} 模式跳过 heavy 列。
 * </p>
 *
 * @param <T> 实体类型
 * @author lijianqiang
 */
public class AutoSetterMapper<T> extends ModelSetterMapper<T> {

    private final Class<T> clazz;

    private final ModelAccessors accessors;

    private final ModelPrimary<T> primary;

    private final boolean brief;

    AutoSetterMapper(Class<T> clazz, ModelAccessors accessors, ModelPrimary<T> primary, boolean brief) {
        this.clazz = clazz;
        this.accessors = accessors;
        this.primary = primary;
        this.brief = brief;
    }

    @Override
    public ModelSetter<T> create(ResultSet rs) throws SQLException {
        T model = newInstance();
        primary.setId(model, rs.getLong(primary.getColumn()));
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
        String baseType = accessor.type();
        if (BaseType.STRING.equals(baseType)) {
            return rs.getString(accessor.column());
        }
        if (BaseType.LONG.equals(baseType)) {
            return rs.getLong(accessor.column());
        }
        if (BaseType.INTEGER.equals(baseType)) {
            return rs.getInt(accessor.column());
        }
        if (BaseType.BOOLEAN.equals(baseType)) {
            return rs.getBoolean(accessor.column());
        }
        if (BaseType.DOUBLE.equals(baseType)) {
            return rs.getDouble(accessor.column());
        }
        throw new JdbcSdkException("not support type:" + baseType + ", column:" + accessor.column());
    }
}
