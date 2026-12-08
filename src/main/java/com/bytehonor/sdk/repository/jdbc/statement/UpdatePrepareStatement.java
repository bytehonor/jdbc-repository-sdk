package com.bytehonor.sdk.repository.jdbc.statement;

import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.core.CollectionKit;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.constant.SqlConstants;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.model.ModelField;
import com.bytehonor.sdk.repository.jdbc.model.ModelGetter;
import com.bytehonor.sdk.repository.jdbc.model.ModelGetterMapper;
import com.bytehonor.sdk.repository.jdbc.sql.SqlCondition;
import com.bytehonor.sdk.repository.jdbc.sql.SqlFormatter;
import com.bytehonor.sdk.repository.jdbc.util.SqlTypeAdapter;
import com.bytehonor.sdk.repository.jdbc.util.SqlColumnUtils;
import com.bytehonor.sdk.repository.jdbc.util.SqlInjectUtils;

/**
 * UPDATE TableName SET c1=?,c2=? WHERE condition
 *
 * 支持更新 空字符串值
 * <p>
 * 参数顺序固定为：先 SET 段参数，再 WHERE 段参数。
 * </p>
 *
 * @author lijianqiang
 */
public class UpdatePrepareStatement extends AbstractPrepareStatement {

    private static final Logger LOG = LoggerFactory.getLogger(UpdatePrepareStatement.class);

    private final List<String> saveColumns;
    private final List<Object> saveValues;
    private final List<Integer> saveTypes;

    public UpdatePrepareStatement(Class<?> clazz, SqlCondition condition) {
        super(clazz, condition);
        this.saveColumns = new ArrayList<String>();
        this.saveValues = new ArrayList<Object>();
        this.saveTypes = new ArrayList<Integer>();
    }

    @Override
    public <T> List<ModelField> prepare(T model, ModelGetterMapper<T> mapper) {
        Tools.requireNonNull(model, "model");
        Tools.requireNonNull(mapper, "mapper");

        ModelGetter<T> getter = mapper.create(model);
        Tools.requireNonNull(getter, "getter");

        // 防止更新列与过滤列冲突（例如 where id=? 同时 set id=?）。
        List<String> filterKeys = condition.getWhere().getKeys();
        List<ModelField> rawFields = getter.getFields();
        List<ModelField> fields = SqlColumnUtils.prepareUpdate(getTable(), rawFields, filterKeys);

        for (ModelField field : fields) {
            saveColumns.add(field.getKey());
            saveValues.add(field.getValue());
            // Java 类型名 -> java.sql.Types 整数值。
            saveTypes.add(SqlTypeAdapter.toSqlType(field.getBaseType()));
        }

        if (LOG.isDebugEnabled()) {
            LOG.debug("prepare saveColumns:{}, saveValues:{}", saveColumns.size(), saveValues.size());
        }
        return fields;
    }

    @Override
    public String sql() {
        if (CollectionKit.isEmpty(saveColumns)) {
            throw new JdbcSdkException("update sql updateColumns empty");
        }
        StringBuilder sql = new StringBuilder();
        sql.append("UPDATE ").append(table.getName()).append(" SET ");
        int idx = 0;
        for (String column : saveColumns) {
            if (idx > 0) {
                sql.append(SqlConstants.CON);
            }
            idx++;
            sql.append(column).append(" = ").append(SqlConstants.PARAM);
        }

        SqlFormatter.connect(sql, condition.getWhere());
        return sql.toString();
    }

    @Override
    public Object[] args() {
        if (CollectionKit.isEmpty(saveValues)) {
            throw new JdbcSdkException("update sql saveValues empty");
        }
        if (condition.ignoreFilter()) {
            throw new JdbcSdkException("update sql condition args isEmpty");
        }

        List<Object> allArgs = new ArrayList<Object>(256);
        allArgs.addAll(saveValues);
        List<Object> args = condition.values();
        allArgs.addAll(args);

        return allArgs.toArray();
    }

    @Override
    public int[] types() {
        if (CollectionKit.isEmpty(saveTypes)) {
            throw new JdbcSdkException("update sql saveTypes empty");
        }
        if (condition.ignoreFilter()) {
            throw new JdbcSdkException("update sql condition args isEmpty");
        }

        List<Integer> allTypes = new ArrayList<Integer>(256);
        allTypes.addAll(saveTypes);
        List<Integer> types = condition.types();
        allTypes.addAll(types);

        return SqlInjectUtils.listArray(allTypes);
    }

}
