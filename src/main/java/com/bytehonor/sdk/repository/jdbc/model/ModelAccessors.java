package com.bytehonor.sdk.repository.jdbc.model;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.ArrayList;
import java.util.List;

import com.bytehonor.sdk.framework.lang.constant.ValueKind;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTable;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableField;

/**
 * 反射访问计划：按 {@link MetaTable} 的字段清单，缓存每个字段的取值 / 赋值句柄。
 * <p>
 * 由 {@link ModelSchema} 在解析时构建一次，行循环里只做句柄调用，不再解析字段名。
 * </p>
 *
 * @author lijianqiang
 */
final class ModelAccessors {

    private final MetaTable table;

    /** 详情读/写：全部字段（不含主键，主键单独处理） */
    private final FieldAccessor[] fields;

    /** 列表读：跳过 heavy 字段 */
    private final FieldAccessor[] briefFields;

    private ModelAccessors(Class<?> clazz, MetaTable table) {
        this.table = table;
        List<FieldAccessor> all = new ArrayList<FieldAccessor>();
        List<FieldAccessor> brief = new ArrayList<FieldAccessor>();
        for (MetaTableField field : table.getFields()) {
            FieldAccessor accessor = FieldAccessor.of(clazz, field);
            all.add(accessor);
            if (field.isHeavy() == false) {
                brief.add(accessor);
            }
        }
        this.fields = all.toArray(new FieldAccessor[0]);
        this.briefFields = brief.toArray(new FieldAccessor[0]);
    }

    static ModelAccessors of(Class<?> clazz, MetaTable table) {
        return new ModelAccessors(clazz, table);
    }

    MetaTable table() {
        return table;
    }

    FieldAccessor[] fields(boolean brief) {
        return brief ? briefFields : fields;
    }

    /**
     * 单字段的取值/赋值句柄。
     */
    static final class FieldAccessor {

        private final String column;

        private final ValueKind kind;

        private final MethodHandle getter;

        private final MethodHandle setter;

        private FieldAccessor(String column, ValueKind kind, MethodHandle getter, MethodHandle setter) {
            this.column = column;
            this.kind = kind;
            this.getter = getter;
            this.setter = setter;
        }

        static FieldAccessor of(Class<?> clazz, MetaTableField field) {
            try {
                String camel = field.getCamel();
                String suffix = Character.toUpperCase(camel.charAt(0)) + camel.substring(1);
                Class<?> fieldType = field.getKind().type();
                MethodHandles.Lookup lookup = MethodHandles.publicLookup();
                MethodHandle getter = lookup.findVirtual(clazz, "get" + suffix, MethodType.methodType(fieldType));
                MethodHandle setter = lookup.findVirtual(clazz, "set" + suffix, MethodType.methodType(void.class, fieldType));
                return new FieldAccessor(field.getColumn(), field.getKind(), getter, setter);
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("no accessor for " + clazz.getName() + "#" + field.getCamel(), e);
            }
        }

        String column() {
            return column;
        }

        ValueKind kind() {
            return kind;
        }

        Object read(Object model) {
            try {
                return getter.invoke(model);
            } catch (Throwable e) {
                throw new IllegalStateException("read failed, column:" + column, e);
            }
        }

        void write(Object model, Object value) {
            try {
                setter.invoke(model, value);
            } catch (Throwable e) {
                throw new IllegalStateException("write failed, column:" + column, e);
            }
        }
    }
}
