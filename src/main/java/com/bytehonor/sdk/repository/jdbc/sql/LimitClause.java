package com.bytehonor.sdk.repository.jdbc.sql;

import com.bytehonor.sdk.framework.lang.constant.HttpConstants;
import com.bytehonor.sdk.framework.lang.constant.PageLimits;

/**
 * LIMIT 子句：渲染 {@code LIMIT offset,limit}。
 * <p>
 * {@code limit == -1} 表示不限条数（不渲染 LIMIT 段）。默认值与上限取自 {@link HttpConstants}，
 * 本类不暴露可修改的全局字段。
 * </p>
 *
 * @author lijianqiang
 */
public final class LimitClause implements SqlPart {

    private static final int LIMIT_DEF = PageLimits.LIMIT_DEF;

    private static final int LIMIT_ALL = PageLimits.LIMIT_NON;

    private int offset;

    private int limit;

    private LimitClause() {
        this.offset = PageLimits.OFFSET_DEF;
        this.limit = LIMIT_DEF;
    }

    public static LimitClause create() {
        return new LimitClause();
    }

    public static LimitClause of(int offset, int limit) {
        LimitClause clause = new LimitClause();
        clause.setOffset(offset);
        clause.setLimit(limit);
        return clause;
    }

    @Override
    public String toSql() {
        if (unlimited()) {
            return "";
        }
        return "LIMIT " + offset + "," + limit;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset > -1 ? offset : PageLimits.OFFSET_DEF;
    }

    public int getLimit() {
        return limit;
    }

    public void setLimit(int limit) {
        if (limit == LIMIT_ALL) {
            this.limit = LIMIT_ALL;
            return;
        }
        this.limit = limit < 1 ? LIMIT_DEF : limit;
    }

    public boolean unlimited() {
        return this.limit == LIMIT_ALL;
    }

    @Override
    public String toString() {
        return toSql();
    }
}
