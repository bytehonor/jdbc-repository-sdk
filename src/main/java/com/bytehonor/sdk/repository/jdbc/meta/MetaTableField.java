package com.bytehonor.sdk.repository.jdbc.meta;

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
    private String underline;

    /**
     * java类型
     */
    private String type;

    /**
     * 是否大字段：{@code @SqlColumn(heavy = true)} 标记，列表投影不取
     */
    private boolean heavy;

    public MetaTableField() {
        this("", "", "");
    }

    public MetaTableField(String camel, String underline, String type) {
        this.camel = camel;
        this.underline = underline;
        this.type = type;
        this.heavy = false;
    }

    public String getCamel() {
        return camel;
    }

    public void setCamel(String camel) {
        this.camel = camel;
    }

    public String getUnderline() {
        return underline;
    }

    public void setUnderline(String underline) {
        this.underline = underline;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public boolean isHeavy() {
        return heavy;
    }

    public void setHeavy(boolean heavy) {
        this.heavy = heavy;
    }

}
