package com.example.bookblog.repository.books;

import com.example.bookblog.domain.books.mapper.BookJournalMapper;
import com.example.bookblog.domain.books.vo.BookJournalVO;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class BookJournalDAO {

    private final BookJournalMapper bookJournalMapper;

    public BookJournalDAO(BookJournalMapper bookJournalMapper) {
        this.bookJournalMapper = bookJournalMapper;
    }

    public Optional<BookJournalVO> findByBookId(Long bookId) {
        return bookJournalMapper.findByBookId(bookId);
    }

    public void save(BookJournalVO bookJournalVO) {
        if (findByBookId(bookJournalVO.getBookId()).isPresent()) {
            bookJournalMapper.update(bookJournalVO);
        } else {
            bookJournalMapper.insert(bookJournalVO);
        }
    }
}
