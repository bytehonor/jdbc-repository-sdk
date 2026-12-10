package com.bytehonor.sdk.repository.jdbc.meta;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.AnnotationUtils;

import com.bytehonor.sdk.framework.lang.constant.ValueKind;
import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.framework.lang.core.Tools;
import com.bytehonor.sdk.repository.jdbc.annotation.SqlColumn;
import com.bytehonor.sdk.repository.jdbc.annotation.SqlTable;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.util.SqlColumnUtils;

/**
 * 单表元数据解析器，负责把注解模型解析为 {@link MetaTable} 并做缓存。
 *
 * @author lijianqiang
 */
public class MetaTableParser {

    private static final Logger LOG = LoggerFactory.getLogger(MetaTableParser.class);

    private static final Map<String, MetaTable> CACHE = new ConcurrentHashMap<String, MetaTable>(1024);

    /**
     * 解析模型元数据，解析后会写入本地静态缓存。
     *
     * @param clazz 模型类型
     * @return 元数据
     */
    public static MetaTable parse(Class<?> clazz) {
        Tools.requireNonNull(clazz, "clazz");

        String clazzName = clazz.getName();
        if (clazz.isAnnotationPresent(SqlTable.class) == false) {
            throw new JdbcSdkException("No SqlTable Annotation, clazz:" + clazzName);
        }

        MetaTable mata = CACHE.get(clazzName);
        if (mata != null) {
            return mata;
        }

        mata = new MetaTable();
        mata.setClazzName(clazzName);

        SqlTable annotation = AnnotationUtils.getAnnotation(clazz, SqlTable.class);
        String primary = annotation.primary();
        if (StringKit.isEmpty(primary)) {
            throw new JdbcSdkException("No SqlTable primary, clazz:" + clazzName);
        }

        mata.setName(annotation.name());
        mata.setPrimary(primary);
        LOG.debug("table name:{}, primary:{}", mata.getName(), primary);

        List<MetaTableField> metaTableFields = new ArrayList<MetaTableField>();
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            String camel = field.getName();
            if (primary.equals(camel)) {
                MetaTableField keyField = new MetaTableField();
                keyField.setCamel(camel);
                keyField.setColumn(primary);
                keyField.setKind(ValueKind.of(field.getType()));
                mata.setPrimaryField(keyField);
                continue;
            }
            if (Modifier.isStatic(field.getModifiers())) {
                continue;
            }

            MetaTableField tableField = new MetaTableField();
            tableField.setCamel(camel);
            tableField.setKind(ValueKind.of(field.getType()));

            String column = "";
            if (field.isAnnotationPresent(SqlColumn.class)) {
                SqlColumn sqlColumn = AnnotationUtils.getAnnotation(field, SqlColumn.class);
                LOG.debug("camel:{}, column name:{}, ignore:{}, heavy:{}", camel, sqlColumn.name(),
                        sqlColumn.ignore(), sqlColumn.heavy());
                if (sqlColumn.ignore()) {
                    continue;
                }
                column = sqlColumn.name();
                tableField.setHeavy(sqlColumn.heavy());
            }
            if (StringKit.isEmpty(column)) {
                LOG.debug("camel:{}, use camelToUnderline", camel);
                column = SqlColumnUtils.camelToUnderline(camel);
            }
            tableField.setColumn(column);
            metaTableFields.add(tableField);
        }
        mata.setFields(metaTableFields);

        mata.finish();
        CACHE.put(clazzName, mata);
        return mata;
    }
}
