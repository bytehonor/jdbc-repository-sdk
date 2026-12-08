package com.bytehonor.sdk.repository.jdbc.dao;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.support.DataAccessUtils;

import com.bytehonor.sdk.framework.lang.bean.ClassGetter;
import com.bytehonor.sdk.framework.lang.bean.function.GetLong;
import com.bytehonor.sdk.framework.lang.bean.function.GetString;
import com.bytehonor.sdk.framework.lang.bean.function.SetLong;
import com.bytehonor.sdk.framework.lang.constant.BaseType;
import com.bytehonor.sdk.framework.lang.constant.SqlOperator;
import com.bytehonor.sdk.framework.lang.query.QueryCondition;
import com.bytehonor.sdk.framework.lang.query.QueryFilterColumn;
import com.bytehonor.sdk.repository.jdbc.constant.Projection;
import com.bytehonor.sdk.repository.jdbc.model.GroupStats;
import com.bytehonor.sdk.repository.jdbc.model.ModelGetterMapper;
import com.bytehonor.sdk.repository.jdbc.model.ModelSetterMapper;

/**
 * 单表 DAO 通用骨架：把「按实体的固定动作」收在这里，子类只声明类型与映射。
 *
 * <p>
 * 读路径分两种投影：
 * </p>
 * <ul>
 * <li>{@link #get(Long)} / {@link #getBy(String, Object, String)} 走 {@link #fullMapper()} + {@link Projection#FULL}；</li>
 * <li>{@link #list(QueryCondition)} 走 {@link #briefMapper()} + {@link Projection#BRIEF}。</li>
 * </ul>
 * <p>
 * 没有 {@code @SqlColumn(heavy = true)} 字段的实体，brief 与 full 等价，子类不需覆盖 {@link #briefMapper()}。
 * 有 heavy 字段时子类必须同时覆盖 {@link #briefMapper()}（不绑这些列）——否则 SQL 未取该列而映射去读，会抛错。
 * </p>
 *
 * @param <T> 实体类型
 * @author lijianqiang
 */
public abstract class AbstractJdbcDao<T> {

    @Autowired
    protected JdbcProxyDao jdbcProxyDao;

    /**
     * 实体类型
     */
    protected abstract Class<T> type();

    /**
     * 写入取值映射（insert / update）
     */
    protected abstract ModelGetterMapper<T> getterMapper();

    /**
     * 详情读映射：绑定全部列
     */
    protected abstract ModelSetterMapper<T> fullMapper();

    /**
     * 列表读映射：默认与详情一致；实体含 heavy 字段时覆盖为不含 heavy 列的映射
     */
    protected ModelSetterMapper<T> briefMapper() {
        return fullMapper();
    }

    public int deleteById(Long id) {
        return jdbcProxyDao.deleteById(type(), id);
    }

    public int delete(QueryCondition condition) {
        return jdbcProxyDao.delete(type(), condition);
    }

    /**
     * 插入并取回自增主键。
     *
     * @param model    实体
     * @param idSetter 主键写回器，如 {@code Entity::setId}
     * @return 入参实体（已写回主键）
     */
    public T insert(T model, SetLong<T> idSetter) {
        long id = jdbcProxyDao.insert(model, getterMapper());
        if (idSetter != null) {
            idSetter.accept(model, id);
        }
        return model;
    }

    public T get(Long id) {
        return jdbcProxyDao.queryById(type(), id, fullMapper());
    }

    /**
     * 按单列唯一查询（详情投影）。
     *
     * @param column   列名（下划线形式）
     * @param value    列值
     * @param javaType 值类型全限定名，见 {@link BaseType}
     * @return 唯一结果，不存在时返回 null
     */
    public T getBy(String column, Object value, String javaType) {
        QueryCondition condition = QueryCondition.one();
        condition.filter(QueryFilterColumn.of(column, value, javaType, SqlOperator.EQ));
        return unique(jdbcProxyDao.query(type(), condition, fullMapper(), Projection.FULL));
    }

    public T getBy(String column, String value) {
        return getBy(column, value, BaseType.STRING);
    }

    public int updateById(T model, Long id) {
        return jdbcProxyDao.updateById(model, id, getterMapper());
    }

    public int update(T model, QueryCondition condition) {
        return jdbcProxyDao.update(model, condition, getterMapper());
    }

    public int count(QueryCondition condition) {
        return jdbcProxyDao.count(type(), condition);
    }

    /**
     * 列表查询（BRIEF 投影，不取 heavy 字段）。
     */
    public List<T> list(QueryCondition condition) {
        return jdbcProxyDao.query(type(), condition, briefMapper(), Projection.BRIEF);
    }

    public List<String> strings(GetString<T> getter, QueryCondition condition) {
        return jdbcProxyDao.strings(type(), getter, condition);
    }

    public List<Long> longs(GetLong<T> getter, QueryCondition condition) {
        return jdbcProxyDao.longs(type(), getter, condition);
    }

    public List<GroupStats> groupCount(ClassGetter<T, ?> getter, QueryCondition condition) {
        return jdbcProxyDao.groupCount(type(), getter, condition);
    }

    /**
     * 唯一结果收敛，供按唯一键查询复用。
     */
    protected T unique(List<T> list) {
        return DataAccessUtils.uniqueResult(list);
    }
}
