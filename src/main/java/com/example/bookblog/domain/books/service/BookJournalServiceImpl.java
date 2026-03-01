package com.example.bookblog.domain.books.service;

import com.example.bookblog.domain.books.converter.BookJournalConverter;
import com.example.bookblog.domain.books.dto.BookJournalDTO;
import com.example.bookblog.domain.books.dto.BookJournalSaveRequestDTO;
import com.example.bookblog.domain.books.vo.BookJournalVO;
import com.example.bookblog.repository.books.BookJournalDAO;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class BookJournalServiceImpl implements BookJournalService {

    private final BookJournalDAO bookJournalDAO;
    private final BookJournalConverter bookJournalConverter;

    public BookJournalServiceImpl(BookJournalDAO bookJournalDAO, BookJournalConverter bookJournalConverter) {
        this.bookJournalDAO = bookJournalDAO;
        this.bookJournalConverter = bookJournalConverter;
    }

    @Override
    public Optional<BookJournalDTO> getByBookId(Long bookId) {
        return bookJournalDAO.findByBookId(bookId).map(bookJournalConverter::toBookJournalDTO);
    }

    @Override
    public void save(Long bookId, BookJournalSaveRequestDTO requestDTO) {
        BookJournalVO bookJournalVO = bookJournalConverter.toBookJournalVO(bookId, requestDTO);
        bookJournalDAO.save(bookJournalVO);
    }
}
