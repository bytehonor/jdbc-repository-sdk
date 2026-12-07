package com.bytehonor.sdk.repository.jdbc.model;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.springframework.jdbc.core.RowMapper;

import com.bytehonor.sdk.framework.lang.core.Tools;

/**
 * 模型行映射抽象类，适配 Spring RowMapper。
 *
 * @author lijianqiang
 */
public abstract class ModelSetterMapper<T> implements RowMapper<T> {

    @Override
    public final T mapRow(ResultSet rs, int rowNum) throws SQLException {
        ModelSetter<T> setters = create(rs);
        Tools.requireNonNull(setters, "setters");
        return setters.model();
    }

    public abstract ModelSetter<T> create(ResultSet rs) throws SQLException;
}
