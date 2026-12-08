package com.bytehonor.sdk.repository.jdbc.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.core.annotation.AliasFor;

/**
 * 字段列映射注解。
 * <p>
 * 用于声明模型字段与数据库列名的对应关系，支持通过 {@code ignore=true}
 * 跳过当前字段的持久化读写。
 * </p>
 * <p>
 * {@code heavy=true} 标记大字段（TEXT / BLOB 等）：详情读（FULL 投影）会取，列表读（BRIEF 投影）不取，
 * SELECT 与结果映射同时生效。与 {@code ignore} 的区别是后者完全不参与任何读写。
 * </p>
 *
 * @author lijianqiang
 */
@Documented
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.FIELD, ElementType.METHOD})
public @interface SqlColumn {

    @AliasFor("name")
    String value() default "";

    @AliasFor("value")
    String name() default "";

    boolean ignore() default false;

    /**
     * 是否为大字段：仅详情投影读取，列表投影既不出现在 SELECT 列集，也不参与结果绑定。
     */
    boolean heavy() default false;
}
