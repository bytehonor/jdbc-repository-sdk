package com.bytehonor.sdk.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.repository.jdbc.annotation.SqlColumn;
import com.bytehonor.sdk.repository.jdbc.annotation.SqlTable;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.model.ModelSchema;

/**
 * 实体结构：一次解析后派生主键、列映射，属性缺失立刻报错。
 */
public class ModelSchemaTest {

    @SqlTable(name = "tbl_schema_probe", primary = "id")
    public static class Probe {

        private Long id;

        @SqlColumn(name = "nick_name")
        private String nickName;

        private Integer age;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getNickName() {
            return nickName;
        }

        public void setNickName(String nickName) {
            this.nickName = nickName;
        }

        public Integer getAge() {
            return age;
        }

        public void setAge(Integer age) {
            this.age = age;
        }
    }

    @Test
    public void schemaDerivesPrimaryAndColumns() {
        ModelSchema<Probe> schema = ModelSchema.of(Probe.class);

        assertNotNull(schema.getPrimary());
        assertEquals("id", schema.getPrimary().getColumn());
        assertEquals("nick_name", schema.columnOf("nickName"));
        assertEquals("age", schema.columnOf("age"));
    }

    @Test
    public void schemaRejectsUnknownProperty() {
        ModelSchema<Probe> schema = ModelSchema.of(Probe.class);

        assertThrows(JdbcSdkException.class, () -> schema.columnOf("notExist"));
    }
}
