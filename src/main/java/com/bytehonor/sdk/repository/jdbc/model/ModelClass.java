package com.bytehonor.sdk.repository.jdbc.model;

import java.util.HashMap;
import java.util.Map;

import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTable;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableField;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableParser;

/**
 * 实体描述符：类型、主键写回器与读写映射。
 * <p>
 * 一个实体只声明一次本对象，DAO 侧不再分别持有 clazz / getter / setter 三段配置。
 * </p>
 * <p>
 * 实例会被 {@code AbstractJdbcDao} 的构造器读取，因此实现方应在静态初始化阶段构建本对象：
 * 父类构造先于子类实例字段初始化，构造器里读实例字段只会拿到 null。
 * </p>
 *
 * @param <T> 实体类型
 * @author lijianqiang
 */
public class ModelClass<T> {

    private final Class<T> clazz;

    private final ModelPrimary<T> primary;

    private final ModelGetterMapper<T> getterMapper;

    private final ModelSetterMapper<T> fullMapper;

    private final ModelSetterMapper<T> briefMapper;

    /** 属性名 -> 列名；构造时构建，来源 @SqlColumn(name)、主键声明或驼峰转下划线 */
    private final Map<String, String> columns;

    private ModelClass(Class<T> clazz, ModelGetterMapper<T> getterMapper, ModelSetterMapper<T> fullMapper,
            ModelSetterMapper<T> briefMapper) {
        this.clazz = clazz;
        this.primary = ModelPrimary.of(clazz);
        this.getterMapper = getterMapper;
        this.fullMapper = fullMapper;
        this.briefMapper = briefMapper != null ? briefMapper : fullMapper;
        this.columns = buildColumns(clazz);
    }

    /**
     * 手写映射路径：读写成由调用方提供，主键访问器仍按 {@code @SqlTable.primary} 解析。
     *
     * @param clazz        实体类型
     * @param getterMapper 写入取值映射
     * @param fullMapper   详情读映射（全部列）
     * @param briefMapper  列表读映射（不含 heavy 列），为 null 时复用 {@code fullMapper}
     */
    public static <T> ModelClass<T> of(Class<T> clazz, ModelGetterMapper<T> getterMapper,
            ModelSetterMapper<T> fullMapper, ModelSetterMapper<T> briefMapper) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(getterMapper, "getterMapper");
        Tools.requireNonNull(fullMapper, "fullMapper");

        return new ModelClass<T>(clazz, getterMapper, fullMapper, briefMapper);
    }

    /**
     * 按实体注解自动生成读写成映射：字段清单来自 {@code @SqlTable} / {@code @SqlColumn}，
     * {@code heavy} 字段只进 full，不进 brief。
     * <p>
     * 生成结果与手写映射等价：getter 跳过空值，主键与时间戳仍由 insert/update 的列处理逻辑负责。
     * </p>
     *
     * @param clazz 实体类型
     */
    public static <T> ModelClass<T> auto(Class<T> clazz) {
        Tools.requireNonNull(clazz, "clazz");

        ModelAccessors accessors = ModelAccessors.of(clazz);
        ModelPrimary<T> primary = ModelPrimary.of(clazz);
        return new ModelClass<T>(clazz,
                new AutoGetterMapper<T>(accessors),
                new AutoSetterMapper<T>(clazz, accessors, primary, false),
                new AutoSetterMapper<T>(clazz, accessors, primary, true));
    }

    /**
     * 按属性名取列名：来源为主键声明或 {@code @SqlColumn(name = ...)}，缺省驼峰转下划线。
     * <p>
     * 供方法引用式查询使用（{@code Entity::getGuid} → {@code guid}），避免手写列名字符串。
     * 属性不存在（含 {@code @SqlColumn(ignore = true)}）直接报错，不做列名兜底猜测。
     * </p>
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

    private static Map<String, String> buildColumns(Class<?> clazz) {
        Map<String, String> map = new HashMap<String, String>();

        MetaTable table = MetaTableParser.parse(clazz);
        MetaTableField primary = table.getPrimaryField();
        if (primary != null) {
            map.put(primary.getCamel(), primary.getUnderline());
        }
        for (MetaTableField field : table.getFields()) {
            map.put(field.getCamel(), field.getUnderline());
        }
        return map;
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

    public ModelGetterMapper<T> getGetterMapper() {
        return getterMapper;
    }

    public ModelSetterMapper<T> getFullMapper() {
        return fullMapper;
    }

    public ModelSetterMapper<T> getBriefMapper() {
        return briefMapper;
    }

}
