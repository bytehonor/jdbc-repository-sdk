package com.bytehonor.sdk.repository.jdbc.statement;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.bytehonor.sdk.repository.jdbc.Student;
import com.bytehonor.sdk.repository.jdbc.model.ModelGetter;
import com.bytehonor.sdk.repository.jdbc.model.ModelGetterMapper;
import com.bytehonor.sdk.repository.jdbc.util.SqlPrinter;

public class InsertPrepareStatementTest {

    private static final Logger LOG = LoggerFactory.getLogger(InsertPrepareStatementTest.class);

    @Test
    public void test() {

        long now = System.currentTimeMillis();
        Student student = new Student();
        student.setId(123L);
        student.setAge(1);
        student.setNickname("boy");
        student.setCreateAt(now);
        student.setUpdateAt(now);

        PrepareStatement statement = new InsertPrepareStatement(Student.class);
        statement.prepare(student, Student.MAPPER);

        String sql = statement.sql();
        Object[] args = statement.args();

        SqlPrinter.print(sql, args);
        statement.check();

        String target = "INSERT INTO tbl_student (age,nickname,update_at,create_at) VALUES (?,?,?,?)";
        assertTrue(target.equals(sql) && args.length == 4, "test");
    }

    @Test
    public void testValueNull() {

        long now = System.currentTimeMillis();
        Student student = new Student();
        student.setId(123L);
        student.setAge(1);
        student.setNickname(null); // null, 不入
        student.setCreateAt(now);
        student.setUpdateAt(now);

        PrepareStatement statement = new InsertPrepareStatement(Student.class);
        statement.prepare(student, Student.MAPPER);

        String sql = statement.sql();
        Object[] args = statement.args();

        LOG.info("testValueNull sql:{}", sql);
        statement.check();

        String target = "INSERT INTO tbl_student (age,update_at,create_at) VALUES (?,?,?)";
        assertTrue(target.equals(sql) && args.length == 3, "testValueNull");
    }

    @Test
    public void testValueEmpty() {

        long now = System.currentTimeMillis();
        Student student = new Student();
        student.setId(123L);
        student.setAge(1);
        student.setNickname(""); // 空, 入
        student.setCreateAt(now);
        student.setUpdateAt(now);

        PrepareStatement statement = new InsertPrepareStatement(Student.class);
        statement.prepare(student, Student.MAPPER);

        String sql = statement.sql();
        Object[] args = statement.args();

        LOG.info("testValueEmpty sql:{}", sql);
        statement.check();

        String target = "INSERT INTO tbl_student (age,nickname,update_at,create_at) VALUES (?,?,?,?)";
        assertTrue(target.equals(sql) && args.length == 4, "testValueEmpty");
    }

    @Test
    public void testTimeNull() {

        Student student = new Student();
        student.setId(123L);
        student.setAge(1);
        student.setNickname("TimeNull");
        student.setCreateAt(null);
        student.setUpdateAt(null);

        PrepareStatement statement = new InsertPrepareStatement(Student.class);
        statement.prepare(student, Student.MAPPER);

        String sql = statement.sql();
        Object[] args = statement.args();

        LOG.info("testTimeNull sql:{}", sql);
        statement.check();

        String target = "INSERT INTO tbl_student (age,nickname,update_at,create_at) VALUES (?,?,?,?)";
        assertTrue(target.equals(sql) && args.length == 4, "testTimeNull");
    }

    @Test
    public void testGetterLess() {

        ModelGetterMapper<Student> less = new ModelGetterMapper<Student>() {

            @Override
            public ModelGetter<Student> create(Student model) {
                ModelGetter<Student> getters = new ModelGetter<Student>(model);

                getters.add(Student::getNickname);
                return getters;
            }

        };

        Student student = new Student();
        student.setId(123L);
        student.setAge(1);
        student.setNickname("TimeNull");
        student.setCreateAt(null);
        student.setUpdateAt(null);

        PrepareStatement statement = new InsertPrepareStatement(Student.class);
        statement.prepare(student, less);

        String sql = statement.sql();
        Object[] args = statement.args();

        LOG.info("testGetterLess sql:{}", sql);
        statement.check();

        String target = "INSERT INTO tbl_student (nickname,update_at,create_at) VALUES (?,?,?)";
        assertTrue(target.equals(sql) && args.length == 3, "testGetterLess");
    }

    @Test
    public void testCost() {

        Student student = new Student();
        student.setId(123L);
        student.setAge(1);
        student.setNickname("TimeNull");
        student.setCreateAt(1L);
        student.setUpdateAt(2L);

        int size = 10000;

        long start = System.currentTimeMillis();
        for (int i = 0; i < size; i++) {
            PrepareStatement statement = new InsertPrepareStatement(Student.class);
            statement.prepare(student, Student.MAPPER);

            statement.sql();
            statement.args();
        }

        LOG.info("testCost cost:{}", System.currentTimeMillis() - start);
    }

    @Test
    public void testAllValueNull() {

        Student student = new Student();
        student.setId(1L);
        student.setAge(null);
        student.setNickname(null);
        student.setCreateAt(null);
        student.setUpdateAt(null);

        boolean isOk = false;
        try {
            PrepareStatement statement = new InsertPrepareStatement(Student.class);
            statement.prepare(student, Student.MAPPER);
        } catch (Exception e) {
            isOk = true;
            LOG.info("testAllValueNull {}", e.getMessage());
        }

        assertTrue(isOk, "testAllValueNull");
    }
}
