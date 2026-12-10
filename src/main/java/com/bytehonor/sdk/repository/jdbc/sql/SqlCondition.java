package com.bytehonor.sdk.repository.jdbc.sql;

import java.util.Collection;
import java.util.List;

import com.bytehonor.sdk.framework.lang.constant.ValueKind;
import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.query.QueryFilter;
import com.bytehonor.sdk.framework.lang.query.QueryOrder;
import com.bytehonor.sdk.framework.lang.query.QueryOrderSet;
import com.bytehonor.sdk.repository.jdbc.sql.rewrite.KeyRewriter;
import com.bytehonor.sdk.repository.jdbc.sql.rewrite.UnderlineRewriter;

/**
 * SQL 条件聚合：统一管理 where / order / limit 三段，供 SELECT、COUNT、DISTINCT、GROUP BY、
 * UPDATE、DELETE、LEFT JOIN 共用。
 * <p>
 * 过滤项之间固定 {@code AND}；本类不承载「条件连接方式」这一维度，因此没有 logic 参数。
 * </p>
 *
 * @author lijianqiang
 */
public class SqlCondition {

    private final WhereClause where;

    private final LimitClause limit;

    private final KeyRewriter rewriter;

    private OrderClause order;

    private SqlCondition(LimitClause limit, KeyRewriter rewriter) {
        this.where = WhereClause.create(rewriter);
        this.order = OrderClause.create(rewriter);
        this.limit = limit;
        this.rewriter = rewriter;
    }

    public static SqlCondition create() {
        return new SqlCondition(LimitClause.create(), new UnderlineRewriter());
    }

    public static SqlCondition create(LimitClause limit) {
        return new SqlCondition(limit, new UnderlineRewriter());
    }

    public static SqlCondition create(KeyRewriter rewriter) {
        return new SqlCondition(LimitClause.create(), rewriter);
    }

    public static SqlCondition create(LimitClause limit, KeyRewriter rewriter) {
        return new SqlCondition(limit, rewriter);
    }

    /**
     * 按主键查询的快捷构造，默认限制为 1 条。
     *
     * @param id 主键值
     * @return 条件对象
     */
    public static SqlCondition id(Long id) {
        if (id == null) {
            throw new NullPointerException("id");
        }
        return create(LimitClause.of(0, 1)).eq("id", id);
    }

    public SqlCondition eq(String column, String value) {
        return this.filter(QueryFilter.eq(column, value));
    }

    public SqlCondition eq(String column, Long value) {
        return this.filter(QueryFilter.eq(column, value));
    }

    public SqlCondition eq(String column, Integer value) {
        return this.filter(QueryFilter.eq(column, value));
    }

    public SqlCondition eq(String column, Boolean value) {
        return this.filter(QueryFilter.eq(column, value));
    }

    public SqlCondition neq(String column, String value) {
        return this.filter(QueryFilter.neq(column, value));
    }

    public SqlCondition neq(String column, Long value) {
        return this.filter(QueryFilter.neq(column, value));
    }

    public SqlCondition neq(String column, Integer value) {
        return this.filter(QueryFilter.neq(column, value));
    }

    public SqlCondition neq(String column, Boolean value) {
        return this.filter(QueryFilter.neq(column, value));
    }

    public SqlCondition gt(String column, Long value) {
        return this.filter(QueryFilter.gt(column, value));
    }

    public SqlCondition gt(String column, Integer value) {
        return this.filter(QueryFilter.gt(column, value));
    }

    public SqlCondition egt(String column, Long value) {
        return this.filter(QueryFilter.egt(column, value));
    }

    public SqlCondition egt(String column, Integer value) {
        return this.filter(QueryFilter.egt(column, value));
    }

    public SqlCondition lt(String column, Long value) {
        return this.filter(QueryFilter.lt(column, value));
    }

    public SqlCondition lt(String column, Integer value) {
        return this.filter(QueryFilter.lt(column, value));
    }

    public SqlCondition elt(String column, Long value) {
        return this.filter(QueryFilter.elt(column, value));
    }

    public SqlCondition elt(String column, Integer value) {
        return this.filter(QueryFilter.elt(column, value));
    }

    public SqlCondition like(String column, String value) {
        return this.filter(QueryFilter.like(column, value));
    }

    public SqlCondition likeLeft(String column, String value) {
        return this.filter(QueryFilter.likeLeft(column, value));
    }

    public SqlCondition likeRight(String column, String value) {
        return this.filter(QueryFilter.likeRight(column, value));
    }

    public <T> SqlCondition in(String column, Collection<T> values, Class<T> type) {
        return this.filter(QueryFilter.inValues(column, values, ValueKind.of(type)));
    }

    public SqlCondition filter(QueryFilter filter) {
        this.where.filter(filter);
        return this;
    }

    public SqlCondition filters(List<QueryFilter> list) {
        if (CollectionKit.isEmpty(list)) {
            return this;
        }
        for (QueryFilter item : list) {
            filter(item);
        }
        return this;
    }

    /**
     * 由排序项集合重建 ORDER BY 段。
     *
     * @param set 排序项集合
     * @return 当前对象
     */
    public SqlCondition order(QueryOrderSet set) {
        this.order = OrderClause.of(set, rewriter);
        return this;
    }

    public SqlCondition order(QueryOrder column) {
        this.order.with(column);
        return this;
    }

    public SqlCondition desc(String column) {
        this.order.with(QueryOrder.desc(column));
        return this;
    }

    public SqlCondition asc(String column) {
        this.order.with(QueryOrder.asc(column));
        return this;
    }

    public boolean canFilter() {
        return where.canFilter();
    }

    public boolean ignoreFilter() {
        return !canFilter();
    }

    public List<Object> values() {
        return where.getValues();
    }

    public List<Integer> types() {
        return where.getSqlTypes();
    }

    public WhereClause getWhere() {
        return where;
    }

    public OrderClause getOrder() {
        return order;
    }

    public LimitClause getLimit() {
        return limit;
    }

    public SqlCondition offset(int offset) {
        this.limit.setOffset(offset);
        return this;
    }

    public SqlCondition limit(int limit) {
        this.limit.setLimit(limit);
        return this;
    }

    public boolean canOrder() {
        return order.canOrder();
    }

    public boolean unlimited() {
        return this.limit.unlimited();
    }
}
