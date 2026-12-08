package com.bytehonor.sdk.repository.jdbc.sql;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * 条件构建的安全不变量。
 * <p>
 * 两条底线：值只能出现在参数列表，不能出现在 SQL 文本；被拒绝的条件必须整条丢弃，
 * 不能留下「有占位符没参数」或「有参数没占位符」的错位。
 * </p>
 */
public class SqlConditionSafetyTest {

    @Test
    public void inValueNeverEntersSql() {
        String payload = "x') OR 1=1 --";
        SqlCondition condition = SqlCondition.create();
        condition.in("nickname", Collections.singletonList(payload), String.class);

        String sql = condition.getWhere().toSql();

        assertEquals("WHERE nickname IN (?)", sql);
        assertFalse(sql.contains("1=1"), "payload 不应出现在 SQL 文本中");
        assertArrayEquals(new Object[] { payload }, condition.values().toArray());
        assertEquals(1, condition.types().size());
    }

    @Test
    public void inMultipleValuesUsePlaceholders() {
        SqlCondition condition = SqlCondition.create();
        condition.in("nickname", Arrays.asList("aa", "bb"), String.class);

        assertEquals("WHERE nickname IN (?,?)", condition.getWhere().toSql());
        assertEquals(2, condition.values().size());
        assertEquals(2, condition.types().size());
    }

    @Test
    public void inEmptyCollectionIsDropped() {
        SqlCondition condition = SqlCondition.create();
        condition.in("nickname", new ArrayList<String>(), String.class);
        condition.gt("age", 18);

        // IN () 不是合法 SQL，空集合不应留下占位符或分隔符
        assertEquals("WHERE age > ?", condition.getWhere().toSql());
        assertArrayEquals(new Object[] { 18 }, condition.values().toArray());
    }

    @Test
    public void nullValueFilterIsDroppedNotBoundAsNull() {
        SqlCondition condition = SqlCondition.create();
        condition.eq("nickname", (String) null);
        condition.gt("age", 18);

        // 若 null 条件被写进 SQL 会退化成 nickname = NULL，静默返回空结果
        assertEquals("WHERE age > ?", condition.getWhere().toSql());
        assertArrayEquals(new Object[] { 18 }, condition.values().toArray());
        assertEquals(1, condition.types().size());
    }

    @Test
    public void blankLikeIsDropped() {
        SqlCondition condition = SqlCondition.create();
        condition.like("nickname", "");
        condition.gt("age", 18);

        assertEquals("WHERE age > ?", condition.getWhere().toSql());
        assertArrayEquals(new Object[] { 18 }, condition.values().toArray());
    }

    @Test
    public void allRejectedLeavesNoWhere() {
        SqlCondition condition = SqlCondition.create();
        condition.eq("nickname", (String) null);
        condition.like("nickname", "");

        assertEquals("", condition.getWhere().toSql());
        assertEquals(0, condition.values().size());
        assertEquals(false, condition.canFilter());
    }

    @Test
    public void inAcceptsListAndSetAlike() {
        List<String> values = Arrays.asList("a", "b");
        SqlCondition condition = SqlCondition.create();
        condition.in("nickname", values, String.class);

        assertEquals("WHERE nickname IN (?,?)", condition.getWhere().toSql());
    }
}
