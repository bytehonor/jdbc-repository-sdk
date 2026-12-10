package com.bytehonor.sdk.repository.jdbc.sql;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.framework.lang.query.QueryCondition;
import com.bytehonor.sdk.repository.jdbc.Student;

public class SqlConverterTest {

    private static final Logger LOG = LoggerFactory.getLogger(SqlConverterTest.class);

    @Test
    public void testConvert() {
        Set<Integer> set = new HashSet<Integer>();
        set.add(1);
        set.add(2);
        set.add(3);
        QueryCondition condition = QueryCondition.and();
        condition.in(Student::getAge, set);
        condition.gt(Student::getCreateAt, System.currentTimeMillis());
        condition.like(Student::getNickname, "boy");
        condition.desc(Student::getAge);

        SqlCondition model = SqlConverter.convert(condition);

        String where = model.getWhere().toSql().trim();
        String target = "WHERE age IN (?,?,?) AND create_at > ? AND nickname LIKE ?";
        LOG.info("where:{}, values:{}", where, model.values());
        LOG.info("order:{}", model.getOrder());
        assertTrue(target.equals(where), "test");
    }

}
