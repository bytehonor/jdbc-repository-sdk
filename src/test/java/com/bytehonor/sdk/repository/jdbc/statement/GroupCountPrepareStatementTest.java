package com.bytehonor.sdk.repository.jdbc.statement;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.query.QueryCondition;
import com.bytehonor.sdk.repository.jdbc.Student;
import com.bytehonor.sdk.repository.jdbc.model.GroupStats;
import com.bytehonor.sdk.repository.jdbc.sql.SqlCondition;
import com.bytehonor.sdk.repository.jdbc.sql.SqlConverter;
import com.bytehonor.sdk.repository.jdbc.util.SqlPrinter;

public class GroupCountPrepareStatementTest {

    private static final Logger LOG = LoggerFactory.getLogger(GroupCountPrepareStatementTest.class);

    @Test
    public void test() {
        Set<Integer> set = new HashSet<Integer>();
        set.add(1);
        set.add(2);
        set.add(3);
        SqlCondition condition = SqlCondition.create();
        condition.in("age", set, Integer.class);
        condition.gt("createAt", System.currentTimeMillis());
        condition.like("nickname", "boy");
        PrepareStatement statement = new GroupCountPrepareStatement(Student.class, Student::getAge, condition);
        String sql = statement.sql();
        Object[] args = statement.args();
        SqlPrinter.print(sql, args);
        statement.check();

        String target = "SELECT `age` AS `value`, COUNT(id) AS `size` FROM tbl_student WHERE age IN (?,?,?) AND create_at > ? AND nickname LIKE ? GROUP BY `age` ORDER BY NULL";
        assertTrue(target.equals(sql) && args.length == 5, "test");
    }

    @Test
    public void testWithOrder() {
        Set<Integer> set = new HashSet<Integer>();
        set.add(1);
        set.add(2);
        set.add(3);
        QueryCondition condition = QueryCondition.and();
        condition.in(Student::getAge, set);
        condition.gt(Student::getCreateAt, System.currentTimeMillis());
        condition.like(Student::getNickname, "boy");
        condition.desc(GroupStats::getSize);
        PrepareStatement statement = new GroupCountPrepareStatement(Student.class, Student::getAge,
                SqlConverter.convert(condition));
        String sql = statement.sql();
        Object[] args = statement.args();

        LOG.info("testWithOrder sql:[{}]", sql);
        statement.check();

        String target = "SELECT `age` AS `value`, COUNT(id) AS `size` FROM tbl_student WHERE age IN (?,?,?) AND create_at > ? AND nickname LIKE ? GROUP BY `age` ORDER BY size DESC";
        assertTrue(target.equals(sql) && args.length == 5, "testWithOrder");
    }
}
