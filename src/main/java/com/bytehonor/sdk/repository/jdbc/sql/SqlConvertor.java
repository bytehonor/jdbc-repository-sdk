package com.bytehonor.sdk.repository.jdbc.sql;

import java.util.ArrayList;
import java.util.List;

import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.framework.lang.query.QueryCondition;
import com.bytehonor.sdk.framework.lang.query.QueryFilter;
import com.bytehonor.sdk.framework.lang.query.QueryFilterColumn;
import com.bytehonor.sdk.framework.lang.query.QueryOrder;
import com.bytehonor.sdk.framework.lang.query.QueryOrderColumn;
import com.bytehonor.sdk.framework.lang.query.QueryPager;
import com.bytehonor.sdk.repository.jdbc.sql.SqlFilter.SqlFilterColumn;
import com.bytehonor.sdk.repository.jdbc.sql.SqlOrder.SqlOrderColumn;
import com.bytehonor.sdk.repository.jdbc.sql.rewrite.KeyRewriter;

/**
 * QueryCondition 到 SqlCondition 的适配转换器。
 *
 * @author lijianqiang
 */
public class SqlConvertor {

    /**
     * 使用默认列重写策略进行转换。
     *
     * @param condition 外部查询条件
     * @return 内部 SQL 条件
     */
    public static SqlCondition convert(QueryCondition condition) {
        Tools.requireNonNull(condition, "condition");

        SqlCondition model = SqlCondition.create(condition.getLogic(), toPager(condition.getPager()));

        model.filters(toFilters(condition.getFilter()));
        model.orders(toOrders(condition.getOrder()));
        return model;
    }

    /**
     * 使用指定列重写策略进行转换。
     *
     * @param condition 外部查询条件
     * @param rewriter 列重写器
     * @return 内部 SQL 条件
     */
    public static SqlCondition convert(QueryCondition condition, KeyRewriter rewriter) {
        Tools.requireNonNull(condition, "condition");

        SqlCondition model = SqlCondition.create(condition.getLogic(), toPager(condition.getPager()), rewriter);

        model.filters(toFilters(condition.getFilter()));
        model.orders(toOrders(condition.getOrder()));
        return model;
    }

    public static List<SqlOrderColumn> toOrders(QueryOrder order) {
        List<SqlOrderColumn> list = new ArrayList<SqlOrderColumn>();
        List<QueryOrderColumn> items = order.getColumns();
        if (CollectionKit.isEmpty(items)) {
            return list;
        }
        for (QueryOrderColumn item : items) {
            list.add(SqlOrderColumn.of(item.getKey(), item.getSorter()));
        }
        return list;
    }

    public static SqlPager toPager(QueryPager pager) {
        return pager != null ? SqlPager.of(pager.getOffset(), pager.getLimit()) : SqlPager.create();
    }

    public static List<SqlFilterColumn> toFilters(QueryFilter filter) {
        List<SqlFilterColumn> list = new ArrayList<SqlFilterColumn>();
        List<QueryFilterColumn> items = filter.getColumns();
        if (CollectionKit.isEmpty(items)) {
            return list;
        }

        for (QueryFilterColumn item : items) {
            list.add(SqlFilterColumn.create(item.getKey(), item.getValue(), item.getType(), item.getOperator()));
        }
        return list;
    }

//    public static SqlFilter toFilter(QueryFilter filter) {
//        Object value = filter.getValue();
//        Object copy = "";
//        String javaType = filter.getType();
//        if (SqlOperator.IN.equals(filter.getOperator())) {
//            copy = SqlFilter.appendIn(SqlAdaptUtils.joinCollection(javaType, value));
//        } else if (SqlOperator.LIKE.equals(filter.getOperator())) {
//            copy = SqlInjectUtils.like(value.toString(), true, true);
//        } else if (SqlOperator.LIKE_LEFT.equals(filter.getOperator())) {
//            copy = SqlInjectUtils.like(value.toString(), true, false);
//        } else if (SqlOperator.LIKE_RIGHT.equals(filter.getOperator())) {
//            copy = SqlInjectUtils.like(value.toString(), false, true);
//        } else {
//            copy = value;
//        }
//        return SqlFilter.create(filter.getKey(), copy, javaType, filter.getOperator());
//    }

}
