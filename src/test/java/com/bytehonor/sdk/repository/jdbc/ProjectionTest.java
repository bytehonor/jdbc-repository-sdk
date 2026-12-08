package com.bytehonor.sdk.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.repository.jdbc.annotation.SqlColumn;
import com.bytehonor.sdk.repository.jdbc.annotation.SqlTable;
import com.bytehonor.sdk.repository.jdbc.constant.Projection;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTable;
import com.bytehonor.sdk.repository.jdbc.meta.MetaTableParser;
import com.bytehonor.sdk.repository.jdbc.sql.SqlCondition;
import com.bytehonor.sdk.repository.jdbc.statement.PrepareStatement;
import com.bytehonor.sdk.repository.jdbc.statement.SelectPrepareStatement;

/**
 * 列投影（heavy 字段）不变量。
 * <p>
 * BRIEF 必须同时影响「SELECT 列集」与「映射绑定列」，这里校验前者；后者由使用方的 briefMapper 保证。
 * </p>
 */
public class ProjectionTest {

    @SqlTable(name = "tbl_projection_probe", primary = "id")
    public static class Probe {

        private Long id;

        private String name;

        @SqlColumn(heavy = true)
        private String body;

        public Long getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        public String getBody() {
            return body;
        }
    }

    @Test
    public void heavyColumnExcludedFromBrief() {
        MetaTable table = MetaTableParser.parse(Probe.class);

        assertTrue(table.columns(Projection.FULL).contains("body"), "FULL 应包含 heavy 列");
        assertFalse(table.columns(Projection.BRIEF).contains("body"), "BRIEF 不应包含 heavy 列");
        assertTrue(table.columns(Projection.BRIEF).contains("name"), "BRIEF 应保留普通列");
        assertTrue(table.columns(Projection.BRIEF).startsWith("id"), "BRIEF 必须包含主键");
    }

    @Test
    public void briefSqlNarrowsSelect() {
        SqlCondition condition = SqlCondition.create();
        condition.eq("name", "x");

        PrepareStatement full = new SelectPrepareStatement(Probe.class, condition, Projection.FULL);
        PrepareStatement brief = new SelectPrepareStatement(Probe.class, condition, Projection.BRIEF);

        String fullSql = full.sql();
        String briefSql = brief.sql();

        assertTrue(fullSql.contains("id, name, body"), "FULL SQL 结构:" + fullSql);
        assertTrue(briefSql.contains("id, name "), "BRIEF SQL 结构:" + briefSql);
        assertFalse(briefSql.contains("body"), "BRIEF SQL 不应出现 heavy 列:" + briefSql);

        // 列集变化不得影响 WHERE 与参数
        assertEquals(fullSql.substring(fullSql.indexOf(" WHERE ")),
                briefSql.substring(briefSql.indexOf(" WHERE ")));
        assertEquals(1, brief.args().length);
    }

    @Test
    public void nullProjectionFallsBackToFull() {
        SqlCondition condition = SqlCondition.create();
        PrepareStatement statement = new SelectPrepareStatement(Probe.class, condition, null);

        assertTrue(statement.sql().contains("body"), "未指定投影时按 FULL 处理:" + statement.sql());
    }

    @Test
    public void entityWithoutHeavyFieldKeepsSameColumns() {
        MetaTable table = MetaTableParser.parse(Student.class);

        assertEquals(table.getFullColumns(), table.columns(Projection.BRIEF), "无 heavy 字段时 BRIEF 应等于 FULL");
    }
}
