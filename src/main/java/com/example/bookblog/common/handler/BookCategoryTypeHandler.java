package com.example.bookblog.common.handler;

import com.example.bookblog.domain.books.enums.BookCategory;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(BookCategory.class)
@MappedJdbcTypes({JdbcType.VARCHAR, JdbcType.CHAR})
public class BookCategoryTypeHandler extends BaseTypeHandler<BookCategory> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, BookCategory parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.name());
    }

    @Override
    public BookCategory getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return value == null ? null : BookCategory.from(value);
    }

    @Override
    public BookCategory getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return value == null ? null : BookCategory.from(value);
    }

    @Override
    public BookCategory getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return value == null ? null : BookCategory.from(value);
    }
}
