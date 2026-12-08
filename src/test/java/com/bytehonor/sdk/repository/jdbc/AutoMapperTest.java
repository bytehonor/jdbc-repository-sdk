package com.bytehonor.sdk.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.sql.ResultSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.repository.jdbc.annotation.SqlColumn;
import com.bytehonor.sdk.repository.jdbc.annotation.SqlTable;
import com.bytehonor.sdk.repository.jdbc.model.ModelClass;
import com.bytehonor.sdk.repository.jdbc.model.ModelField;

/**
 * 自动映射（{@link ModelClass#auto}）与手写映射的等价性。
 * <p>
 * 期望值来自迁移前的手写映射：主键写回、按列类型 typed 读取、空值不写列、heavy 列不进 brief。
 * </p>
 */
public class AutoMapperTest {

    @SqlTable(name = "tbl_auto_probe", primary = "id")
    public static class Probe {

        private Long id;

        private String nickname;

        private Integer age;

        private Double score;

        private Boolean enabled;

        @SqlColumn(heavy = true)
        private String body;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNickname() {
            return nickname;
        }

        public void setNickname(String nickname) {
            this.nickname = nickname;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }

        public Double getScore() {
            return score;
        }

        public void setScore(Double score) {
            this.score = score;
        }

        public Boolean getEnabled() {
            return enabled;
        }

        public void setEnabled(Boolean enabled) {
            this.enabled = enabled;
        }

        public String getBody() {
            return body;
        }

        public void setBody(String body) {
            this.body = body;
        }
    }

    @Test
    public void fullMapperFillsEveryColumnIncludingHeavy() throws Exception {
        ModelClass<Probe> model = ModelClass.auto(Probe.class, Probe::setId);

        Probe probe = model.getFullMapper().mapRow(resultSet(), 0);

        assertEquals(Long.valueOf(7L), probe.getId());
        assertEquals("boy", probe.getNickname());
        assertEquals(Integer.valueOf(18), probe.getAge());
        assertEquals(Double.valueOf(1.5), probe.getScore());
        assertEquals(Boolean.TRUE, probe.getEnabled());
        assertEquals("big-json", probe.getBody());
    }

    @Test
    public void briefMapperSkipsHeavyColumn() throws Exception {
        ModelClass<Probe> model = ModelClass.auto(Probe.class, Probe::setId);

        Probe probe = model.getBriefMapper().mapRow(resultSet(), 0);

        assertEquals("boy", probe.getNickname());
        assertNull(probe.getBody(), "brief 投影不应绑定 heavy 字段");
    }

    @Test
    public void getterSkipsNullValuesAndExcludesPrimary() {
        ModelClass<Probe> model = ModelClass.auto(Probe.class, Probe::setId);

        Probe probe = new Probe();
        probe.setId(9L);
        probe.setNickname("ann");

        List<ModelField> fields = model.getGetterMapper().create(probe).getFields();

        assertEquals(1, fields.size(), "只应有非空且非主键的列:" + fields.size());
        assertEquals("nickname", fields.get(0).getKey());
        assertEquals("ann", fields.get(0).getValue());
    }

    @Test
    public void getterKeepsHeavyColumnForWrite() {
        ModelClass<Probe> model = ModelClass.auto(Probe.class, Probe::setId);

        Probe probe = new Probe();
        probe.setNickname("ann");
        probe.setBody("payload");

        List<ModelField> fields = model.getGetterMapper().create(probe).getFields();

        assertTrue(fields.stream().anyMatch(f -> "body".equals(f.getKey())), "写入必须包含 heavy 列");
        assertEquals(2, fields.size());
    }

    private static ResultSet resultSet() {
        Map<String, Object> values = new HashMap<String, Object>();
        values.put("id", 7L);
        values.put("nickname", "boy");
        values.put("age", 18);
        values.put("score", 1.5D);
        values.put("enabled", Boolean.TRUE);
        values.put("body", "big-json");

        InvocationHandler handler = (proxy, method, args) -> {
            String name = method.getName();
            if ("getString".equals(name) || "getLong".equals(name) || "getInt".equals(name)
                    || "getBoolean".equals(name) || "getDouble".equals(name)) {
                Object value = values.get((String) args[0]);
                return value == null ? primitiveDefault(method.getReturnType()) : value;
            }
            throw new UnsupportedOperationException(name);
        };
        return (ResultSet) Proxy.newProxyInstance(AutoMapperTest.class.getClassLoader(),
                new Class<?>[] { ResultSet.class }, handler);
    }

    private static Object primitiveDefault(Class<?> type) {
        if (type == long.class) {
            return 0L;
        }
        if (type == int.class) {
            return 0;
        }
        if (type == boolean.class) {
            return false;
        }
        if (type == double.class) {
            return 0.0D;
        }
        return null;
    }
}
