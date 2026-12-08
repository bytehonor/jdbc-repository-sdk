package com.bytehonor.sdk.repository.jdbc.sql;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.constant.QueryLogic;
import com.bytehonor.sdk.framework.lang.constant.SqlOperator;
import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.repository.jdbc.constant.SqlConstants;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.sql.SqlFilter.SqlFilterColumn;
import com.bytehonor.sdk.repository.jdbc.sql.rewrite.KeyRewriter;

/**
 * WHERE 子句构建器，负责维护过滤表达式、参数值和参数类型。
 * <p>
 * 不变量：{@code ?} 占位符个数必须与 values / sqlTypes / javaTypes 的长度一致。
 * 因此「不接受的条件」必须在写入 SQL 之前丢弃，{@link #filter(SqlFilterColumn)} 是唯一入口。
 * </p>
 *
 * @author lijianqiang
 */
public class SqlWhere implements SqlPart {

    private static final Logger LOG = LoggerFactory.getLogger(SqlWhere.class);

    private final QueryLogic logic;

    private final SqlFilter filter;

    private final KeyRewriter rewriter;

    private final StringBuilder sql;

    /** 经过重写后的列名（通常为下划线或带前缀）。 */
    private final List<String> keys;

    private final List<Object> values;

    private final List<Integer> sqlTypes;

    private final List<String> javaTypes;

    private SqlWhere(QueryLogic logic, KeyRewriter rewriter) {
        this.logic = logic != null ? logic : QueryLogic.AND;
        this.filter = SqlFilter.plain();
        this.rewriter = rewriter;
        this.sql = new StringBuilder();
        this.keys = new ArrayList<String>();
        this.values = new ArrayList<Object>();
        this.sqlTypes = new ArrayList<Integer>();
        this.javaTypes = new ArrayList<String>();
    }

    public static SqlWhere create(QueryLogic logic, KeyRewriter rewriter) {
        return new SqlWhere(logic, rewriter);
    }

    /**
     * 追加一个过滤列。
     * <p>
     * 判定与写入必须在同一处完成：条件被拒绝时既不能进 SQL，也不能进参数列表，否则会出现
     * 「SQL 有占位符但无参数」或「有参数但 SQL 无占位符」的错位。
     * </p>
     *
     * @param column 过滤列
     * @return 当前对象
     */
    public SqlWhere filter(SqlFilterColumn column) {
        if (SqlFilterColumn.accept(column) == false) {
            LOG.debug("filter rejected, key:{}", column == null ? null : column.getKey());
            return this;
        }
        if (SqlOperator.IN.equals(column.getOperator()) && CollectionKit.isEmpty(asCollection(column.getValue()))) {
            // IN () 不是合法 SQL，空集合视作无条件
            LOG.debug("in filter empty, key:{}", column.getKey());
            return this;
        }

        filter.add(column);
        doRead(column);
        return this;
    }

    private void doRead(SqlFilterColumn column) {
        // 通过 KeyRewriter 统一列名（例如驼峰转下划线、或补 m./s. 前缀）。
        String key = rewriter.rewrite(column.getKey());
        if (StringKit.isEmpty(key)) {
            return;
        }

        if (keys.size() > 0) {
            this.sql.append(SqlConstants.BLANK).append(logic.getKey()).append(SqlConstants.BLANK);
        }
        this.keys.add(key); // keys 只做记录，不与占位符一一对应。

        if (SqlOperator.IN.equals(column.getOperator())) {
            appendIn(key, column);
            return;
        }

        this.sql.append(SqlFilter.patternOf(key, column.getOperator()));
        this.values.add(SqlFilter.valueOf(column));
        this.sqlTypes.add(column.getSqlType());
        this.javaTypes.add(column.getJavaType());
    }

    /**
     * IN 条件逐元素占位：值一律作为参数绑定，不参与 SQL 文本拼接。
     */
    private void appendIn(String key, SqlFilterColumn column) {
        Collection<?> items = asCollection(column.getValue());
        this.sql.append(key).append(" IN (");
        int index = 0;
        for (Object item : items) {
            if (index > 0) {
                this.sql.append(SqlConstants.CON);
            }
            index++;
            this.sql.append(SqlConstants.PARAM);
            this.values.add(item);
            this.sqlTypes.add(column.getSqlType());
            this.javaTypes.add(column.getJavaType());
        }
        this.sql.append(")");
    }

    private static Collection<?> asCollection(Object value) {
        if (value instanceof Collection) {
            return (Collection<?>) value;
        }
        throw new JdbcSdkException(
                "IN filter requires Collection, was:" + (value == null ? "null" : value.getClass().getName()));
    }

    @Override
    public String toString() {
        return toSql();
    }

    public boolean canFilter() {
        return filter.canFilter();
    }

    @Override
    public String toSql() {
        if (canFilter() == false) {
            return "";
        }

        StringBuilder sb = new StringBuilder();
        sb.append("WHERE ").append(sql.toString());
        return sb.toString().trim();
    }

    public QueryLogic getLogic() {
        return logic;
    }

    public List<String> getKeys() {
        return keys;
    }

    public List<String> getJavaTypes() {
        return javaTypes;
    }

    public List<Object> getValues() {
        return values;
    }

    public List<Integer> getSqlTypes() {
        return sqlTypes;
    }

}
