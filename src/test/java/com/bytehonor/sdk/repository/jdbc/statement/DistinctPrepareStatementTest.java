package com.bytehonor.sdk.repository.jdbc.statement;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.repository.jdbc.Student;
import com.bytehonor.sdk.repository.jdbc.sql.SqlCondition;
import com.bytehonor.sdk.repository.jdbc.util.SqlPrinter;

public class DistinctPrepareStatementTest {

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
        condition.desc("age");
        PrepareStatement statement = new DistinctPrepareStatement(Student.class, Student::getAge, condition);
        String sql = statement.sql();
        Object[] args = statement.args();

        SqlPrinter.print(sql, args);
        statement.check();

        String target = "SELECT DISTINCT(age) FROM tbl_student WHERE age IN (?,?,?) AND create_at > ? AND nickname LIKE ?";
        assertTrue(target.equals(sql) && args.length == 5, "test");
    }

    @Test
    public void testNonFilter() {
        SqlCondition condition = SqlCondition.create();
        PrepareStatement statement = new DistinctPrepareStatement(Student.class, Student::getAge, condition);
        String sql = statement.sql();
        Object[] args = statement.args();

        SqlPrinter.print(sql, args);
        statement.check();

        assertTrue("SELECT DISTINCT(age) FROM tbl_student".equals(sql) && args.length == 0, "testNonFilter");
    }
}
