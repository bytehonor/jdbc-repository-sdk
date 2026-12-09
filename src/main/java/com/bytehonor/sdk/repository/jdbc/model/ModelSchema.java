package com.bytehonor.sdk.repository.jdbc.model;

import java.util.HashMap;
import java.util.Map;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTable;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableField;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableParser;

/**
 * 实体结构：一次解析 {@link MetaTableParser}，派生出主键访问器、字段访问计划与属性到列的映射。
 * <p>
 * 所有派生集中在这里完成，{@link ModelClass} 只负责绑定读写映射，不再重复解析元数据。
 * </p>
 *
 * @param <T> 实体类型
 * @author lijianqiang
 */
public final class ModelSchema<T> {

    private final Class<T> clazz;

    private final ModelPrimary<T> primary;

    private final ModelAccessors accessors;

    /** 属性名 -> 列名；含主键，来源 @SqlColumn(name) 或驼峰转下划线 */
    private final Map<String, String> columns;

    private ModelSchema(Class<T> clazz, MetaTable table) {
        this.clazz = clazz;
        this.primary = ModelPrimary.of(clazz, table);
        this.accessors = ModelAccessors.of(clazz, table);
        this.columns = buildColumns(table);
    }

    /**
     * 解析并冻结实体结构，每个实体类型只应调用一次。
     *
     * @param clazz 实体类型
     */
    public static <T> ModelSchema<T> of(Class<T> clazz) {
        Tools.requireNonNull(clazz, "clazz");

        return new ModelSchema<T>(clazz, MetaTableParser.parse(clazz));
    }

    private static Map<String, String> buildColumns(MetaTable table) {
        Map<String, String> map = new HashMap<String, String>();

        MetaTableField primary = table.getPrimaryField();
        if (primary != null) {
            map.put(primary.getCamel(), primary.getUnderline());
        }
        for (MetaTableField field : table.getFields()) {
            map.put(field.getCamel(), field.getUnderline());
        }
        return map;
    }

    /**
     * 按属性名取列名；属性不存在（含 {@code @SqlColumn(ignore = true)}）直接报错，不做列名猜测。
     *
     * @param camel 属性名
     * @return 列名（下划线形式）
     */
    public String columnOf(String camel) {
        Tools.requireNonNull(camel, "camel");

        String column = columns.get(camel);
        if (column == null) {
            throw new JdbcSdkException("No column for property:" + camel + ", clazz:" + clazz.getName());
        }
        return column;
    }

    public Class<T> getClazz() {
        return clazz;
    }

    /**
     * 主键访问器（限定 Long）
     */
    public ModelPrimary<T> getPrimary() {
        return primary;
    }

    ModelAccessors accessors() {
        return accessors;
    }
}
