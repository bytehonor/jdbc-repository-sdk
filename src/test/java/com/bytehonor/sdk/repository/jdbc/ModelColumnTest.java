package com.bytehonor.sdk.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.repository.jdbc.annotation.SqlColumn;
import com.bytehonor.sdk.repository.jdbc.annotation.SqlTable;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.model.ModelClass;

/**
 * 属性名 → 列名解析：方法引用式查询（{@code getBy(Entity::getGuid, guid)}）依赖这条链路。
 */
public class ModelColumnTest {

    @SqlTable(name = "tbl_col_probe", primary = "id")
    public static class Probe {

        private Long id;

        @SqlColumn(name = "custom_col")
        private String custom;

        private String nickName;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getCustom() {
            return custom;
        }

        public void setCustom(String custom) {
            this.custom = custom;
        }

        public String getNickName() {
            return nickName;
        }

        public void setNickName(String nickName) {
            this.nickName = nickName;
        }
    }

    @Test
    public void customColumnNameWins() {
        ModelClass<Probe> model = ModelClass.auto(Probe.class);

        assertEquals("custom_col", model.columnOf("custom"));
    }

    @Test
    public void camelFallsBackToUnderline() {
        ModelClass<Probe> model = ModelClass.auto(Probe.class);

        assertEquals("nick_name", model.columnOf("nickName"));
    }

    @Test
    public void primaryResolvedFromDeclaration() {
        ModelClass<Probe> model = ModelClass.auto(Probe.class);

        // 主键不参与 MetaTable.fields，由 primaryField 单独提供
        assertEquals("id", model.columnOf("id"));
    }

    @Test
    public void unknownPropertyIsRejected() {
        ModelClass<Probe> model = ModelClass.auto(Probe.class);

        assertThrows(JdbcSdkException.class, () -> model.columnOf("notExist"));
    }
}
