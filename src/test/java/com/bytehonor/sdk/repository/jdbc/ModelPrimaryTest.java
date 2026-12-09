package com.bytehonor.sdk.repository.jdbc;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

import com.bytehonor.sdk.repository.jdbc.annotation.SqlTable;
import com.bytehonor.sdk.repository.jdbc.exception.JdbcSdkException;
import com.bytehonor.sdk.repository.jdbc.model.ModelPrimary;

/**
 * 主键访问器：读写回环 + 主键类型限定。
 */
public class ModelPrimaryTest {

    @SqlTable(name = "tbl_primary_probe", primary = "id")
    public static class LongKey {

        private Long id;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }
    }

    @SqlTable(name = "tbl_primary_probe2", primary = "code")
    public static class StringKey {

        private String code;

        public String getCode() {
            return code;
        }

        public void setCode(String code) {
            this.code = code;
        }
    }

    @Test
    public void longPrimaryRoundTrip() {
        ModelPrimary<LongKey> primary = ModelPrimary.of(LongKey.class);

        LongKey model = new LongKey();
        primary.setId(model, 42L);

        assertEquals("id", primary.getColumn());
        assertEquals(Long.valueOf(42L), primary.getId(model));
        assertEquals(Long.valueOf(42L), model.getId());
    }

    @Test
    public void nonLongPrimaryIsRejected() {
        JdbcSdkException e = assertThrows(JdbcSdkException.class, () -> ModelPrimary.of(StringKey.class));
        assertEquals(true, e.getMessage().contains("Primary must be Long"));
    }
}
