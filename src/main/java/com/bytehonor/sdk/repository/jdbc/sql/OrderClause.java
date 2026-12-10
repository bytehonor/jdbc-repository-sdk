package com.bytehonor.sdk.repository.jdbc.sql;

import java.util.ArrayList;
import java.util.List;

import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.framework.lang.query.QueryOrder;
import com.bytehonor.sdk.framework.lang.query.QueryOrderSet;
import com.bytehonor.sdk.repository.jdbc.constant.SqlConstants;
import com.bytehonor.sdk.repository.jdbc.sql.rewrite.KeyRewriter;

/**
 * ORDER BY 子句：把 {@link QueryOrderSet} 渲染成 SQL 片段。
 * <p>
 * 与 {@link QueryOrderSet} 分工：{@code QueryOrderSet} 只存「按哪些列、什么方向排」，本类负责列名重写与文本拼接。
 * </p>
 *
 * @author lijianqiang
 */
public final class OrderClause implements SqlPart {

    private final List<QueryOrder> orders;

    private final KeyRewriter rewriter;

    private OrderClause(KeyRewriter rewriter) {
        this.orders = new ArrayList<QueryOrder>();
        this.rewriter = rewriter;
    }

    public static OrderClause create(KeyRewriter rewriter) {
        return new OrderClause(rewriter);
    }

    /**
     * 由排序项集合构造。
     *
     * @param set      排序项集合，可为 null
     * @param rewriter 列名重写器
     * @return 子句对象
     */
    public static OrderClause of(QueryOrderSet set, KeyRewriter rewriter) {
        OrderClause clause = new OrderClause(rewriter);
        if (set != null) {
            for (QueryOrder order : set.getOrders()) {
                clause.with(order);
            }
        }
        return clause;
    }

    public OrderClause with(QueryOrder order) {
        if (order == null) {
            return this;
        }
        if (StringKit.isEmpty(order.getColumn()) || StringKit.isEmpty(order.getSorter())) {
            return this;
        }
        this.orders.add(order);
        return this;
    }

    public boolean canOrder() {
        return !orders.isEmpty();
    }

    @Override
    public String toSql() {
        if (canOrder() == false) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("ORDER BY ");
        int index = 0;
        for (QueryOrder order : orders) {
            if (index > 0) {
                sb.append(SqlConstants.CON).append(SqlConstants.BLANK);
            }
            sb.append(rewriter.rewrite(order.getColumn())).append(SqlConstants.BLANK).append(order.getSorter());
            index++;
        }
        return sb.toString().trim();
    }

    public List<QueryOrder> getOrders() {
        return orders;
    }

    @Override
    public String toString() {
        return toSql();
    }
}
