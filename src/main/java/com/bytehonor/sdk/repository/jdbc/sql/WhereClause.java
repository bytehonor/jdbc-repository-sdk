package com.bytehonor.sdk.repository.jdbc.sql;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.constant.ValueOperator;
import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.framework.lang.query.QueryFilter;
import com.bytehonor.sdk.repository.jdbc.constant.SqlOperator;
import com.bytehonor.sdk.repository.jdbc.constant.SqlConstants;
import com.bytehonor.sdk.repository.jdbc.constant.SqlValueTypes;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.sql.rewrite.KeyRewriter;
import com.bytehonor.sdk.repository.jdbc.util.SqlColumnUtils;
import com.bytehonor.sdk.repository.jdbc.util.SqlInjectUtils;

/**
 * WHERE 子句：把 {@link QueryFilter} 渲染成 SQL 片段与绑定参数。
 * <p>
 * 不变量：{@code ?} 占位符个数必须与 values / types 长度一致。因此「不能进入 SQL 的条件」必须在写入文本之前丢弃，
 * {@link #filter(QueryFilter)} 是唯一入口，判定与写入在同一处完成。
 * </p>
 * <p>
 * 过滤项之间固定 {@code AND}，本类不接受其它连接方式。
 * </p>
 *
 * @author lijianqiang
 */
public final class WhereClause implements SqlPart {

    private static final Logger LOG = LoggerFactory.getLogger(WhereClause.class);

    private final KeyRewriter rewriter;

    private final StringBuilder sql;

    /** 重写后的列名，供 UPDATE 排除 SET 与 WHERE 重复列使用。 */
    private final List<String> columns;

    private final List<Object> values;

    private final List<Integer> sqlTypes;

    private WhereClause(KeyRewriter rewriter) {
        this.rewriter = rewriter;
        this.sql = new StringBuilder();
        this.columns = new ArrayList<String>();
        this.values = new ArrayList<Object>();
        this.sqlTypes = new ArrayList<Integer>();
    }

    public static WhereClause create(KeyRewriter rewriter) {
        return new WhereClause(rewriter);
    }

    /**
     * 追加一个过滤项。
     * <p>
     * 结构校验由 {@link QueryFilter#accept(QueryFilter)} 负责；列名可安全进入 SQL、LIKE 值非空，
     * 是渲染层的补充校验。被拒绝的条件既不进 SQL 文本，也不进参数列表。
     * </p>
     *
     * @param filter 过滤项
     * @return 当前对象
     */
    public WhereClause filter(QueryFilter filter) {
        if (accept(filter) == false) {
            LOG.debug("filter rejected, column:{}", filter == null ? null : filter.getColumn());
            return this;
        }

        String column = rewriter.rewrite(filter.getColumn());
        if (StringKit.isEmpty(column)) {
            return this;
        }

        if (columns.size() > 0) {
            sql.append(SqlConstants.BLANK).append(SqlConstants.AND).append(SqlConstants.BLANK);
        }
        columns.add(column);

        if (ValueOperator.IN.equals(filter.getOperator())) {
            appendIn(column, filter);
            return this;
        }

        sql.append(column).append(SqlConstants.BLANK).append(SqlOperator.of(filter.getOperator()))
                .append(SqlConstants.BLANK);
        sql.append(SqlConstants.PARAM);
        values.add(renderValue(filter));
        sqlTypes.add(SqlValueTypes.of(filter.getKind()));
        return this;
    }

    /**
     * 渲染层校验：结构有效、列名只含字母数字下划线、LIKE 值非空。
     */
    private static boolean accept(QueryFilter filter) {
        if (QueryFilter.accept(filter) == false) {
            return false;
        }

        if (ValueOperator.LIKE.equals(filter.getOperator()) && StringKit.isEmpty(filter.getValue().toString())) {
            return false;
        }

        if (ValueOperator.IN.equals(filter.getOperator()) && CollectionKit.isEmpty(asCollection(filter.getValue()))) {
            // IN () 不是合法 SQL，空集合视作无条件
            LOG.debug("in filter empty, column:{}", filter.getColumn());
            return false;
        }

        SqlColumnUtils.acceptChar(filter.getColumn());
        return true;
    }

    /**
     * LIKE 家族在渲染时补 {@code %}，条件对象本身保存原始值。
     */
    private static Object renderValue(QueryFilter filter) {
        Object value = filter.getValue();
        ValueOperator operator = filter.getOperator();
        if (ValueOperator.LIKE.equals(operator)) {
            return SqlInjectUtils.like(value.toString(), true, true);
        }
        if (ValueOperator.LIKE_LEFT.equals(operator)) {
            return SqlInjectUtils.like(value.toString(), true, false);
        }
        if (ValueOperator.LIKE_RIGHT.equals(operator)) {
            return SqlInjectUtils.like(value.toString(), false, true);
        }
        return value;
    }

    /**
     * IN 条件逐元素占位：值一律作为参数绑定，不参与 SQL 文本拼接。
     */
    private void appendIn(String column, QueryFilter filter) {
        Collection<?> items = asCollection(filter.getValue());
        sql.append(column).append(" IN (");
        int index = 0;
        for (Object item : items) {
            if (index > 0) {
                sql.append(SqlConstants.CON);
            }
            index++;
            sql.append(SqlConstants.PARAM);
            values.add(item);
            sqlTypes.add(SqlValueTypes.of(filter.getKind()));
        }
        sql.append(")");
    }

    private static Collection<?> asCollection(Object value) {
        if (value instanceof Collection) {
            return (Collection<?>) value;
        }
        throw new JdbcSdkException(
                "IN filter requires Collection, was:" + (value == null ? "null" : value.getClass().getName()));
    }

    public boolean canFilter() {
        return !columns.isEmpty();
    }

    @Override
    public String toSql() {
        if (canFilter() == false) {
            return "";
        }
        return "WHERE " + sql.toString().trim();
    }

    public List<String> getColumns() {
        return columns;
    }

    public List<Object> getValues() {
        return values;
    }

    public List<Integer> getSqlTypes() {
        return sqlTypes;
    }

    @Override
    public String toString() {
        return toSql();
    }
}
