package com.bytehonor.sdk.repository.jdbc.meta;

import com.bytehonor.sdk.framework.lang.constant.ValueKind;

/**
 * 表字段元信息。
 *
 * @author lijianqiang
 */
public class MetaTableField {

    /**
     * 如：updateAt
     */
    private String camel;

    /**
     * 如：update_at
     */
    private String column;

    /**
     * 值类型
     */
    private ValueKind kind;

    /**
     * 是否大字段：{@code @SqlColumn(heavy = true)} 标记，列表投影不取
     */
    private boolean heavy;

    public MetaTableField() {
        this.camel = "";
        this.column = "";
        this.kind = null;
        this.heavy = false;
    }

    public String getCamel() {
        return camel;
    }

    public void setCamel(String camel) {
        this.camel = camel;
    }

    public String getColumn() {
        return column;
    }

    public void setColumn(String column) {
        this.column = column;
    }

    public ValueKind getKind() {
        return kind;
    }

    public void setKind(ValueKind kind) {
        this.kind = kind;
    }

    public boolean isHeavy() {
        return heavy;
    }

    public void setHeavy(boolean heavy) {
        this.heavy = heavy;
    }

}
