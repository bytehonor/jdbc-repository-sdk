package com.bytehonor.sdk.repository.jdbc.model;

/**
 * 按 {@link ModelAccessors} 自动读取实体字段值的取值映射。
 * <p>
 * 与手写 {@code getter.add(Entity::getXxx)} 等价：字段清单来自 {@code @SqlTable} / {@code @SqlColumn}，
 * 空值跳过（不写入列），主键与时间戳的自动填充仍由 {@code SqlColumnUtils} 处理。
 * </p>
 *
 * @param <T> 实体类型
 * @author lijianqiang
 */
public class AutoGetterMapper<T> implements ModelGetterMapper<T> {

    private final ModelAccessors accessors;

    AutoGetterMapper(ModelSchema<T> schema) {
        this.accessors = schema.accessors();
    }

    @Override
    public ModelGetter<T> create(T model) {
        ModelGetter<T> getter = ModelGetter.of(model);
        for (ModelAccessors.FieldAccessor accessor : accessors.fields(false)) {
            Object value = accessor.read(model);
            if (value == null) {
                continue;
            }
            getter.add(accessor.column(), value);
        }
        return getter;
    }
}
