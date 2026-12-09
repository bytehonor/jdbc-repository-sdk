package com.bytehonor.sdk.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.repository.jdbc.annotation.SqlTable;
import com.bytehonor.sdk.repository.jdbc.dao.AbstractJdbcDao;
import com.bytehonor.sdk.repository.jdbc.model.ModelClass;

/**
 * 基类便捷构造器：只传实体类即可装配描述符。
 */
public class AbstractJdbcDaoConstructorTest {

    @SqlTable(name = "tbl_ctor_probe", primary = "id")
    public static class Probe {

        private Long id;

        private String name;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }
    }

    private static class ProbeDao extends AbstractJdbcDao<Probe> {

        ProbeDao() {
            super(Probe.class);
        }

        ModelClass<Probe> modelClass() {
            return model();
        }
    }

    @Test
    public void classConstructorBuildsModelClass() {
        ProbeDao dao = new ProbeDao();

        assertEquals(Probe.class, dao.modelClass().getClazz());
        assertEquals("id", dao.modelClass().getPrimary().getColumn());
        assertEquals("name", dao.modelClass().columnOf("name"));
    }
}
