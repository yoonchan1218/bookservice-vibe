package com.example.bookblog.common.handler;

import com.example.bookblog.domain.books.enums.BookReadingStatus;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.MappedJdbcTypes;
import org.apache.ibatis.type.MappedTypes;

import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@MappedTypes(BookReadingStatus.class)
@MappedJdbcTypes({JdbcType.VARCHAR, JdbcType.CHAR})
public class BookReadingStatusTypeHandler extends BaseTypeHandler<BookReadingStatus> {

    @Override
    public void setNonNullParameter(PreparedStatement ps, int i, BookReadingStatus parameter, JdbcType jdbcType) throws SQLException {
        ps.setString(i, parameter.name());
    }

    @Override
    public BookReadingStatus getNullableResult(ResultSet rs, String columnName) throws SQLException {
        String value = rs.getString(columnName);
        return value == null ? null : BookReadingStatus.from(value);
    }

    @Override
    public BookReadingStatus getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
        String value = rs.getString(columnIndex);
        return value == null ? null : BookReadingStatus.from(value);
    }

    @Override
    public BookReadingStatus getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
        String value = cs.getString(columnIndex);
        return value == null ? null : BookReadingStatus.from(value);
    }
}
