package com.bytehonor.sdk.repository.jdbc.sql;

import com.bytehonor.sdk.framework.lang.core.StringKit;
import com.bytehonor.sdk.repository.jdbc.constant.SqlConstants;

/**
 * SQL 片段拼接工具。
 *
 * @author lijianqiang
 */
public class SqlFormatter {

    public static void connect(StringBuilder sb, SqlPart... parts) {
        for (SqlPart part : parts) {
            String sql = part.toSql();
            if (StringKit.isEmpty(sql)) {
                continue;
            }
            sb.append(SqlConstants.BLANK).append(sql);
        }
    }

}
