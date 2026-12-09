package com.bytehonor.sdk.repository.jdbc.model;

import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * 实体描述符：绑定实体结构与读写成三个映射。
 * <p>
 * 实体结构（主键、访问计划、属性列映射）由 {@link ModelSchema} 解析一次，本类只负责绑定映射。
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

    private final ModelSchema<T> schema;

    private final ModelGetterMapper<T> getterMapper;

    private final ModelSetterMapper<T> fullMapper;

    private final ModelSetterMapper<T> briefMapper;

    private ModelClass(ModelSchema<T> schema, ModelGetterMapper<T> getterMapper,
            ModelSetterMapper<T> fullMapper, ModelSetterMapper<T> briefMapper) {
        this.schema = schema;
        this.getterMapper = getterMapper;
        this.fullMapper = fullMapper;
        this.briefMapper = briefMapper != null ? briefMapper : fullMapper;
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

        return new ModelClass<T>(ModelSchema.of(clazz), getterMapper, fullMapper, briefMapper);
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

        ModelSchema<T> schema = ModelSchema.of(clazz);
        return new ModelClass<T>(schema,
                new AutoGetterMapper<T>(schema),
                new AutoSetterMapper<T>(schema, false),
                new AutoSetterMapper<T>(schema, true));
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
        return schema.columnOf(camel);
    }

    public Class<T> getClazz() {
        return schema.getClazz();
    }

    /**
     * 主键访问器（限定 Long）
     */
    public ModelPrimary<T> getPrimary() {
        return schema.getPrimary();
    }

    /**
     * 实体结构（主键、访问计划、属性列映射）
     */
    public ModelSchema<T> getSchema() {
        return schema;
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
