package com.example.bookblog.domain.books.mapper;

import com.example.bookblog.domain.books.vo.BookJournalVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface BookJournalMapper {

    Optional<BookJournalVO> findByBookId(@Param("bookId") Long bookId);

    int insert(BookJournalVO bookJournalVO);

    int update(BookJournalVO bookJournalVO);
}
