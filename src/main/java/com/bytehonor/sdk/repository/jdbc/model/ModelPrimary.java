package com.bytehonor.sdk.repository.jdbc.model;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTable;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableField;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableParser;

/**
 * 实体主键访问器：按 {@code @SqlTable.primary} 定位主键字段，缓存取值与写回句柄。
 * <p>
 * 主键限定为 {@code Long}：insert 的主键回填来自 JDBC 的自增数值键（返回 {@code long}），
 * 非 Long 主键在这里直接拒绝，避免静默错配。
 * </p>
 *
 * @param <T> 实体类型
 * @author lijianqiang
 */
public final class ModelPrimary<T> {
    
    /** 主键支持的 Java 类型：包装类与其原始类型 */
    private static final String PRIMARY_TYPE = Long.class.getName();

    private static final String PRIMARY_PRIMITIVE_TYPE = Long.TYPE.getName();

    private final String column;

    private final MethodHandle getter;

    private final MethodHandle setter;

    private ModelPrimary(String column, MethodHandle getter, MethodHandle setter) {
        this.column = column;
        this.getter = getter;
        this.setter = setter;
    }

    public static <T> ModelPrimary<T> of(Class<T> clazz) {
        MetaTable table = MetaTableParser.parse(clazz);
        MetaTableField field = table.getPrimaryField();
        if (field == null) {
            throw new JdbcSdkException("No primary field, clazz:" + clazz.getName());
        }

        String type = field.getType();
        if (acceptType(type) == false) {
            throw new JdbcSdkException(
                    "Primary must be Long, clazz:" + clazz.getName() + ", field:" + field.getCamel() + ", type:" + type);
        }

        String camel = field.getCamel();
        String suffix = Character.toUpperCase(camel.charAt(0)) + camel.substring(1);
        try {
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            MethodHandle getter = lookup.findVirtual(clazz, "get" + suffix, MethodType.methodType(Long.class));
            MethodHandle setter = lookup.findVirtual(clazz, "set" + suffix, MethodType.methodType(void.class, Long.class));
            return new ModelPrimary<T>(field.getUnderline(), getter, setter);
        } catch (ReflectiveOperationException e) {
            throw new JdbcSdkException("No primary accessor, clazz:" + clazz.getName() + ", field:" + camel, e);
        }
    }

    /**
     * 主键列名（下划线形式）
     */
    public String getColumn() {
        return column;
    }

    /**
     * 读取主键值
     */
    public Long getId(T entity) {
        try {
            return (Long) getter.invoke(entity);
        } catch (Throwable e) {
            throw new JdbcSdkException("Read primary failed, column:" + column, e);
        }
    }

    /**
     * 写回自增主键
     */
    public void setId(T entity, long id) {
        try {
            setter.invoke(entity, Long.valueOf(id));
        } catch (Throwable e) {
            throw new JdbcSdkException("Write primary failed, column:" + column, e);
        }
    }
    
    private static boolean acceptType(String type) {
        return PRIMARY_TYPE.equals(type) || PRIMARY_PRIMITIVE_TYPE.equals(type);
    }
}
