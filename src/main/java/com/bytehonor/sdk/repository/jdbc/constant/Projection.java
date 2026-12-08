package com.bytehonor.sdk.repository.jdbc.constant;

/**
 * 查询列投影。
 * <p>
 * {@link #FULL} 取全部列；{@link #BRIEF} 排除 {@code @SqlColumn(heavy = true)} 标记的大字段（TEXT 等）。
 * 投影同时决定 SELECT 的列集与结果映射绑定的列，两者必须一致，否则会出现「查了不绑」或「绑了没查」。
 * </p>
 *
 * @author lijianqiang
 */
public enum Projection {

    /** 全部列，用于详情读 */
    FULL,

    /** 排除 heavy 列，用于列表读 */
    BRIEF
}
