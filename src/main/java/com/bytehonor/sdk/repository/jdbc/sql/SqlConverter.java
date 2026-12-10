package com.bytehonor.sdk.repository.jdbc.sql;

import java.util.Objects;

import com.bytehonor.sdk.framework.lang.query.QueryCondition;
import com.bytehonor.sdk.framework.lang.query.QueryPager;
import com.bytehonor.sdk.repository.jdbc.sql.rewrite.KeyRewriter;
import com.bytehonor.sdk.repository.jdbc.sql.rewrite.UnderlineRewriter;

/**
 * {@link QueryCondition} 到 {@link SqlCondition} 的适配器。
 * <p>
 * 只做「换容器」：分页取值、过滤项引用转移、排序项重建。过滤项是同一个 {@code QueryFilter} 对象，
 * 不做字段搬运，也没有类型二次转换。
 * </p>
 *
 * @author lijianqiang
 */
public final class SqlConverter {

    private SqlConverter() {
    }

    /**
     * 使用默认列重写策略（驼峰转下划线）。
     *
     * @param condition 外部查询条件
     * @return 内部 SQL 条件
     */
    public static SqlCondition convert(QueryCondition condition) {
        return convert(condition, new UnderlineRewriter());
    }

    /**
     * 使用指定列重写策略（例如 LEFT JOIN 的 {@code m.} / {@code s.} 前缀）。
     *
     * @param condition 外部查询条件
     * @param rewriter  列重写器
     * @return 内部 SQL 条件
     */
    public static SqlCondition convert(QueryCondition condition, KeyRewriter rewriter) {
        Objects.requireNonNull(condition, "condition");
        Objects.requireNonNull(rewriter, "rewriter");

        QueryPager pager = condition.getPager();
        SqlCondition model = SqlCondition.create(LimitClause.of(pager.getOffset(), pager.getLimit()), rewriter);
        model.filters(condition.getFilterSet().getFilters());
        model.order(condition.getOrderSet());
        return model;
    }
}
