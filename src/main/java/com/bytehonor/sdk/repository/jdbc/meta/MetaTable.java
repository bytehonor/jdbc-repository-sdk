package com.bytehonor.sdk.repository.jdbc.meta;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.repository.jdbc.constant.Projection;

/**
 * 单表元数据定义，包含表名、主键、字段与列集合。
 *
 * @author lijianqiang
 */
public class MetaTable implements Serializable {

    private static final long serialVersionUID = 6830586578834793702L;

    /**
     * Model Clazz
     */
    private String clazzName;

    /**
     * Table Name
     */
    private String name;

    /**
     * Table Primary Key
     */
    private String primary;

    private List<MetaTableField> fields;

    /**
     * 主键字段（camel/列名/类型），不参与 fields
     */
    private MetaTableField primaryField;

    private Set<String> camels;

    private Set<String> underlines;

    private String fullColumns;

    /**
     * 排除 heavy 字段后的列集，列表投影使用
     */
    private String briefColumns;

    public MetaTable() {
        this.clazzName = "";
        this.name = "";
        this.primary = "";
        this.fields = new ArrayList<MetaTableField>();
        this.camels = new HashSet<String>();
        this.underlines = new HashSet<String>();
    }

    /**
     * 计算并冻结列缓存，供查询 SQL 直接复用。
     * <p>
     * 同时生成两份列集：{@code fullColumns} 含全部列；{@code briefColumns} 排除
     * {@code heavy} 字段（列表投影用）。无 heavy 字段时两者相同。
     * </p>
     */
    public void finish() {
        if (StringKit.isEmpty(fullColumns) == false) {
            return;
        }
        camels = new HashSet<String>();
        underlines = new HashSet<String>();
        StringBuilder full = new StringBuilder();
        StringBuilder brief = new StringBuilder();
        full.append(primary);
        brief.append(primary);
        for (MetaTableField field : fields) {
            camels.add(field.getCamel());
            underlines.add(field.getUnderline());
            full.append(", ").append(field.getUnderline());
            if (field.isHeavy() == false) {
                brief.append(", ").append(field.getUnderline());
            }
        }
        fullColumns = full.toString();
        briefColumns = brief.toString();
    }

    public String getClazzName() {
        return clazzName;
    }

    public void setClazzName(String clazzName) {
        this.clazzName = clazzName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrimary() {
        return primary;
    }

    public void setPrimary(String primary) {
        this.primary = primary;
    }

    public MetaTableField getPrimaryField() {
        return primaryField;
    }

    public void setPrimaryField(MetaTableField primaryField) {
        this.primaryField = primaryField;
    }

    public List<MetaTableField> getFields() {
        return fields;
    }

    public void setFields(List<MetaTableField> fields) {
        this.fields = fields;
    }

    public Set<String> getCamels() {
        return camels;
    }

    public void setCamels(Set<String> camels) {
        this.camels = camels;
    }

    public Set<String> getUnderlines() {
        return underlines;
    }

    public void setUnderlines(Set<String> underlines) {
        this.underlines = underlines;
    }

    public String getFullColumns() {
        return fullColumns;
    }

    public void setFullColumns(String fullColumns) {
        this.fullColumns = fullColumns;
    }

    public String getBriefColumns() {
        return briefColumns;
    }

    /**
     * 按投影取 SELECT 列集。
     *
     * @param projection 投影，为 null 时按 {@link Projection#FULL} 处理
     * @return 逗号分隔的列名
     */
    public String columns(Projection projection) {
        if (Projection.BRIEF.equals(projection) && StringKit.isEmpty(briefColumns) == false) {
            return briefColumns;
        }
        return fullColumns;
    }

}
