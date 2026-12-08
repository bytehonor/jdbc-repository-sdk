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
import com.bytehonor.sdk.repository.jdbc.util.SqlTypeAdapter;
import com.bytehonor.sdk.repository.jdbc.util.SqlColumnUtils;
import com.bytehonor.sdk.repository.jdbc.util.SqlInjectUtils;

/**
 * INSERT INTO TableName (columns) VALUE (values)
 *
 * INSERT 语句构造器，prepare 后写入列、值、类型缓存。
 *
 * @author lijianqiang
 */
public class InsertPrepareStatement extends AbstractPrepareStatement {

    private static final Logger LOG = LoggerFactory.getLogger(InsertPrepareStatement.class);

    private final List<String> saveColumns;
    private final List<Object> saveValues;
    private final List<Integer> saveTypes;

    public InsertPrepareStatement(Class<?> clazz) {
        super(clazz, null);
        this.saveColumns = new ArrayList<String>();
        this.saveValues = new ArrayList<Object>();
        this.saveTypes = new ArrayList<Integer>();
    }

    /**
     * 从模型中提取待保存字段并转换成 SQL 类型。
     */
    @Override
    public <T> List<ModelField> prepare(T model, ModelGetterMapper<T> mapper) {
        Tools.requireNonNull(model, "model");
        Tools.requireNonNull(mapper, "mapper");

        ModelGetter<T> getter = mapper.create(model);
        Tools.requireNonNull(getter, "getter");

        List<ModelField> rawFields = getter.getFields();
        List<ModelField> fields = SqlColumnUtils.prepareInsert(getTable(), rawFields);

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
            throw new JdbcSdkException("insert sql insertColumns empty");
        }
        StringBuilder sql = new StringBuilder();
        sql.append("INSERT INTO ").append(table.getName());
        int idx = 0;
        StringBuilder columnHolder = new StringBuilder();
        StringBuilder paramHolder = new StringBuilder();
        for (String column : saveColumns) {
            if (idx > 0) {
                columnHolder.append(SqlConstants.CON);
                paramHolder.append(SqlConstants.CON);
            }
            idx++;
            columnHolder.append(column);
            paramHolder.append(SqlConstants.PARAM);
        }

        sql.append(" (").append(columnHolder.toString()).append(") VALUES (").append(paramHolder.toString())
                .append(")");
        return sql.toString();
    }

    @Override
    public Object[] args() {
        if (CollectionKit.isEmpty(saveValues)) {
            throw new JdbcSdkException("insert sql saveValues empty");
        }
        return saveValues.toArray();
    }

    @Override
    public int[] types() {
        if (CollectionKit.isEmpty(saveTypes)) {
            throw new JdbcSdkException("insert sql saveTypes empty");
        }
        return SqlInjectUtils.listArray(saveTypes);
    }

}
