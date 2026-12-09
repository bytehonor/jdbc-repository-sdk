package com.bytehonor.sdk.repository.jdbc.dao;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.support.DataAccessUtils;

import com.bytehonor.sdk.framework.lang.bean.ClassGetter;
import com.bytehonor.sdk.framework.lang.bean.Getters;
import com.bytehonor.sdk.framework.lang.bean.function.GetBoolean;
import com.bytehonor.sdk.framework.lang.bean.function.GetInteger;
import com.bytehonor.sdk.framework.lang.bean.function.GetLong;
import com.bytehonor.sdk.framework.lang.bean.function.GetString;
import com.bytehonor.sdk.framework.lang.constant.BaseType;
import com.bytehonor.sdk.framework.lang.constant.SqlOperator;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.framework.lang.query.QueryCondition;
import com.bytehonor.sdk.framework.lang.query.QueryFilterColumn;
import com.bytehonor.sdk.repository.jdbc.constant.Projection;
import com.bytehonor.sdk.repository.jdbc.model.GroupStats;
import com.bytehonor.sdk.repository.jdbc.model.ModelClass;

/**
 * 单表 DAO 通用骨架：把「按实体的固定动作」收在这里，子类只提供 {@link ModelClass} 描述符。
 *
 * <p>
 * 读路径分两种投影：
 * </p>
 * <ul>
 * <li>{@link #get(Long)} / {@link #getBy(String, Object, String)} 走 full 映射 + {@link Projection#FULL}；</li>
 * <li>{@link #list(QueryCondition)} 走 brief 映射 + {@link Projection#BRIEF}。</li>
 * </ul>
 * <p>
 * 没有 {@code @SqlColumn(heavy = true)} 字段的实体，brief 与 full 等价，{@link ModelClass#of} 的 briefMapper
 * 传 null 即可。有 heavy 字段时必须传一个不绑这些列的映射——否则 SQL 未取该列而映射去读，会抛错。
 * </p>
 * <p>
 * 子类在构造器中通过 {@code super(MODEL)} 注入 {@link ModelClass}，基类不回调子类代码。
 * </p>
 *
 * @param <T> 实体类型
 * @author lijianqiang
 */
public abstract class AbstractJdbcDao<T> {

    @Autowired
    protected JdbcProxyDao jdbcProxyDao;

    private final ModelClass<T> model;

    /**
     * 按实体类自动装配读写映射，DAOx 只需要 {@code super(Entity.class)}。
     *
     * @param clazz 实体类型
     */
    protected AbstractJdbcDao(Class<T> clazz) {
        this(ModelClass.auto(Tools.requireNonNull(clazz, "clazz")));
    }

    /**
     * 由子类注入自定义描述符（需要手写 mapper 时使用）。
     * <p>
     * 刻意不在构造器里回调子类方法：父类构造先于子类字段初始化，那样的虚调用只能读到 null。
     * </p>
     *
     * @param model 实体描述符，非空
     */
    protected AbstractJdbcDao(ModelClass<T> model) {
        this.model = Tools.requireNonNull(model, "model");
    }

    public int deleteById(Long id) {
        return jdbcProxyDao.deleteById(model.getClazz(), id);
    }

    public int delete(QueryCondition condition) {
        return jdbcProxyDao.delete(model.getClazz(), condition);
    }

    /**
     * 插入并取回自增主键，主键写回器取自 {@link ModelClass#getPrimary()}。
     *
     * @param entity 实体
     * @return 入参实体（已写回主键）
     */
    public T insert(T entity) {
        long id = jdbcProxyDao.insert(entity, model.getGetterMapper());
        model.getPrimary().setId(entity, id);
        return entity;
    }

    public T get(Long id) {
        return jdbcProxyDao.queryById(model.getClazz(), id, model.getFullMapper());
    }

    /**
     * 按单列唯一查询（详情投影）。
     *
     * @param column   列名（下划线形式）
     * @param value    列值
     * @param baseType 值类型全限定名，见 {@link BaseType}
     * @return 唯一结果，不存在时返回 null
     */
    public T getBy(String column, Object value, String baseType) {
        Objects.requireNonNull(column, "column");
        Objects.requireNonNull(value, "value");

        QueryCondition condition = QueryCondition.one();
        condition.filter(QueryFilterColumn.of(column, value, baseType, SqlOperator.EQ));
        return unique(jdbcProxyDao.query(model.getClazz(), condition, model.getFullMapper(), Projection.FULL));
    }

    public T getBy(String column, String value) {
        return getBy(column, value, BaseType.STRING);
    }

    /**
     * 按属性唯一查询：列名由方法引用解析，避免手写字符串列名后改名漏改。
     *
     * @param getter 属性 getter，如 {@code Entity::getGuid}
     * @param value  属性值，非空
     * @return 唯一结果，不存在时返回 null
     */
    public T getBy(GetString<T> getter, String value) {
        return getByGetter(getter, value, BaseType.STRING);
    }

    public T getBy(GetLong<T> getter, Long value) {
        return getByGetter(getter, value, BaseType.LONG);
    }

    public T getBy(GetInteger<T> getter, Integer value) {
        return getByGetter(getter, value, BaseType.INTEGER);
    }

    public T getBy(GetBoolean<T> getter, Boolean value) {
        return getByGetter(getter, value, BaseType.BOOLEAN);
    }

    private T getByGetter(ClassGetter<T, ?> getter, Object value, String baseType) {
        Objects.requireNonNull(getter, "getter");
        Objects.requireNonNull(value, "value");

        String camel = Getters.field(getter);
        QueryCondition condition = QueryCondition.one();
        condition.filter(QueryFilterColumn.of(model.columnOf(camel), value, baseType, SqlOperator.EQ));
        return unique(jdbcProxyDao.query(model.getClazz(), condition, model.getFullMapper(), Projection.FULL));
    }

    /**
     * 按条件取唯一结果（详情投影）。
     * <p>
     * 供「多条件 / 非等值 / 带排序」的唯一查询使用；单列等值用 {@link #getBy} 重载更简洁。
     * </p>
     *
     * @param condition 查询条件
     * @return 唯一结果，不存在时返回 null
     */
    public T getOne(QueryCondition condition) {
        Objects.requireNonNull(condition, "condition");

        return unique(jdbcProxyDao.query(model.getClazz(), condition, model.getFullMapper(), Projection.FULL));
    }

    /**
     * 按实体自身主键更新。
     */
    public int update(T entity) {
        return jdbcProxyDao.updateById(entity, model.getPrimary().getId(entity), model.getGetterMapper());
    }

    public int updateById(T entity, Long id) {
        return jdbcProxyDao.updateById(entity, id, model.getGetterMapper());
    }

    public int update(T entity, QueryCondition condition) {
        return jdbcProxyDao.update(entity, condition, model.getGetterMapper());
    }

    public int count(QueryCondition condition) {
        return jdbcProxyDao.count(model.getClazz(), condition);
    }

    /**
     * 列表查询（BRIEF 投影，不取 heavy 字段）。
     */
    public List<T> list(QueryCondition condition) {
        return jdbcProxyDao.query(model.getClazz(), condition, model.getBriefMapper(), Projection.BRIEF);
    }

    public List<String> strings(GetString<T> getter, QueryCondition condition) {
        return jdbcProxyDao.strings(model.getClazz(), getter, condition);
    }

    public List<Long> longs(GetLong<T> getter, QueryCondition condition) {
        return jdbcProxyDao.longs(model.getClazz(), getter, condition);
    }
    
    public List<Integer> integers(GetInteger<T> getter, QueryCondition condition) {
        return jdbcProxyDao.integers(model.getClazz(), getter, condition);
    }

    public List<GroupStats> groupCount(ClassGetter<T, ?> getter, QueryCondition condition) {
        return jdbcProxyDao.groupCount(model.getClazz(), getter, condition);
    }

    /**
     * 唯一结果收敛，供按唯一键查询复用。
     */
    protected T unique(List<T> list) {
        return DataAccessUtils.uniqueResult(list);
    }

    /**
     * 实体描述符（供子类判断投影等场景使用）。
     */
    protected ModelClass<T> model() {
        return model;
    }
}
