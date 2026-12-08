package com.bytehonor.sdk.repository.jdbc.statement;

import com.bytehonor.sdk.repository.jdbc.constant.Projection;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.sql.SqlCondition;
import com.bytehonor.sdk.repository.jdbc.sql.SqlFormatter;
import com.bytehonor.sdk.repository.jdbc.util.SqlInjectUtils;

/**
 * SELECT columns FROM TableName WHERE condition Order Page
 *
 * 标准分页查询语句构造器。
 *
 * @author lijianqiang
 */
public class SelectPrepareStatement extends AbstractPrepareStatement {

    private final Projection projection;

    public SelectPrepareStatement(Class<?> clazz, SqlCondition condition) {
        this(clazz, condition, Projection.FULL);
    }

    public SelectPrepareStatement(Class<?> clazz, SqlCondition condition, Projection projection) {
        super(clazz, condition);
        this.projection = projection != null ? projection : Projection.FULL;
    }

    @Override
    public String sql() {
        StringBuilder sql = new StringBuilder();
        sql.append("SELECT ").append(table.columns(projection)).append(" FROM ").append(table.getName());
        SqlFormatter.connect(sql, condition.getWhere(), condition.getOrder(), condition.getPager());
        return sql.toString();
    }

    @Override
    public Object[] args() {
        if (condition.ignoreFilter()) {
            if (condition.getPager() == null) {
                // 禁全表无分页查询
                throw new JdbcSdkException("select sql condition args isEmpty");
            }
            return new Object[0];
        }
        return condition.values().toArray();
    }

    @Override
    public int[] types() {
        if (condition.ignoreFilter()) {
            return new int[0];
        }
        return SqlInjectUtils.listArray(condition.types());
    }
}
