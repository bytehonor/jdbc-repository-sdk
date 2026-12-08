package com.bytehonor.sdk.repository.jdbc.model;

import java.util.HashMap;
import java.util.Map;

import com.bytehonor.sdk.framework.lang.bean.function.SetLong;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableField;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableParser;
import com.bytehonor.sdk.repository.jdbc.util.SqlColumnUtils;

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

    private final SetLong<T> idSetter;

    private final ModelGetterMapper<T> getterMapper;

    private final ModelSetterMapper<T> fullMapper;

    private final ModelSetterMapper<T> briefMapper;

    /** camel -> 列名；懒加载，来源 @SqlColumn(name) 或驼峰转下划线 */
    private volatile Map<String, String> columns;

    private ModelClass(Class<T> clazz, SetLong<T> idSetter, ModelGetterMapper<T> getterMapper,
            ModelSetterMapper<T> fullMapper, ModelSetterMapper<T> briefMapper) {
        this.clazz = clazz;
        this.idSetter = idSetter;
        this.getterMapper = getterMapper;
        this.fullMapper = fullMapper;
        this.briefMapper = briefMapper != null ? briefMapper : fullMapper;
    }

    /**
     * @param clazz         实体类型
     * @param idSetter     主键写回器，如 {@code Entity::setId}
     * @param getterMapper 写入取值映射
     * @param fullMapper   详情读映射（全部列）
     * @param briefMapper  列表读映射（不含 heavy 列），为 null 时复用 {@code fullMapper}
     */
    public static <T> ModelClass<T> of(Class<T> clazz, SetLong<T> idSetter, ModelGetterMapper<T> getterMapper,
            ModelSetterMapper<T> fullMapper, ModelSetterMapper<T> briefMapper) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(idSetter, "idSetter");
        Tools.requireNonNull(getterMapper, "getterMapper");
        Tools.requireNonNull(fullMapper, "fullMapper");

        return new ModelClass<T>(clazz, idSetter, getterMapper, fullMapper, briefMapper);
    }

    /**
     * 按实体注解自动生成读写成映射：字段清单来自 {@code @SqlTable} / {@code @SqlColumn}，
     * {@code heavy} 字段只进 full，不进 brief。
     * <p>
     * 生成结果与手写映射等价：getter 跳过空值，主键与时间戳仍由 insert/update 的列处理逻辑负责。
     * </p>
     *
     * @param clazz     实体类型
     * @param idSetter 主键写回器
     */
    public static <T> ModelClass<T> auto(Class<T> clazz, SetLong<T> idSetter) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(idSetter, "idSetter");

        ModelAccessors accessors = ModelAccessors.of(clazz);
        return new ModelClass<T>(clazz, idSetter,
                new AutoGetterMapper<T>(accessors),
                new AutoSetterMapper<T>(clazz, accessors, idSetter, false),
                new AutoSetterMapper<T>(clazz, accessors, idSetter, true));
    }

    /**
     * 按属性名取列名：优先 {@code @SqlColumn(name = ...)}，否则驼峰转下划线。
     * <p>
     * 供方法引用式查询使用（{@code Entity::getGuid} → {@code guid}），避免手写列名字符串。
     * </p>
     *
     * @param camel 属性名
     * @return 列名（下划线形式）
     */
    public String columnOf(String camel) {
        Tools.requireNonNull(camel, "camel");

        Map<String, String> snapshot = columns;
        if (snapshot == null) {
            snapshot = buildColumns(clazz);
            columns = snapshot;
        }
        String column = snapshot.get(camel);
        return column != null ? column : SqlColumnUtils.camelToUnderline(camel);
    }

    private static Map<String, String> buildColumns(Class<?> clazz) {
        Map<String, String> map = new HashMap<String, String>();
        for (MetaTableField field : MetaTableParser.parse(clazz).getFields()) {
            map.put(field.getCamel(), field.getUnderline());
        }
        return map;
    }

    public Class<T> getClazz() {
        return clazz;
    }

    public SetLong<T> getIdSetter() {
        return idSetter;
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
