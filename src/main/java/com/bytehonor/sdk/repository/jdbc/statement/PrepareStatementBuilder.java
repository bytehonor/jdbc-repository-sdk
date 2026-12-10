package com.bytehonor.sdk.repository.jdbc.statement;

import com.bytehonor.sdk.framework.lang.bean.function.ClassGetter;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.constant.Projection;
import com.bytehonor.sdk.repository.jdbc.sql.SqlCondition;

/**
 * PrepareStatement 工厂入口。
 *
 * @author lijianqiang
 */
public final class PrepareStatementBuilder {

    public static PrepareStatement select(Class<?> clazz, SqlCondition condition) {
        return select(clazz, condition, Projection.FULL);
    }

    public static PrepareStatement select(Class<?> clazz, SqlCondition condition, Projection projection) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(condition, "condition");

        return new SelectPrepareStatement(clazz, condition, projection);
    }

    public static PrepareStatement selectById(Class<?> clazz, Long id) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(id, "id");

        return select(clazz, SqlCondition.id(id));
    }

    public static PrepareStatement selectCount(Class<?> clazz, SqlCondition condition) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(condition, "condition");

        return new SelectCountPrepareStatement(clazz, condition);
    }

    public static <T> PrepareStatement distinct(Class<T> clazz, ClassGetter<T, ?> getter, SqlCondition condition) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(getter, "getter");
        Tools.requireNonNull(condition, "condition");

        return new DistinctPrepareStatement(clazz, getter, condition);
    }

    public static PrepareStatement insert(Class<?> clazz) {
        Tools.requireNonNull(clazz, "clazz");

        return new InsertPrepareStatement(clazz);
    }

    public static PrepareStatement update(Class<?> clazz, SqlCondition condition) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(condition, "condition");

        return new UpdatePrepareStatement(clazz, condition);
    }

    public static PrepareStatement updateById(Class<?> clazz, Long id) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(id, "id");

        return new UpdatePrepareStatement(clazz, SqlCondition.id(id));
    }

    public static PrepareStatement delete(Class<?> clazz, SqlCondition condition) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(condition, "condition");

        return new DeletePrepareStatement(clazz, condition);
    }

    public static PrepareStatement deleteById(Class<?> clazz, Long id) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(id, "id");

        return delete(clazz, SqlCondition.id(id));
    }

    public static <T> PrepareStatement groupCount(Class<T> clazz, ClassGetter<T, ?> getter, SqlCondition condition) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(getter, "getter");
        Tools.requireNonNull(condition, "condition");

        return new GroupCountPrepareStatement(clazz, getter, condition);
    }

    public static PrepareStatement leftJoin(Class<?> clazz, SqlCondition condition) {
        Tools.requireNonNull(clazz, "clazz");
        Tools.requireNonNull(condition, "condition");

        return new LeftJoinPrepareStatement(clazz, condition);
    }

}
