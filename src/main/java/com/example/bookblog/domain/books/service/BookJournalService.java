package com.example.bookblog.domain.books.service;

import com.example.bookblog.domain.books.dto.BookJournalDTO;
import com.example.bookblog.domain.books.dto.BookJournalSaveRequestDTO;

import java.util.Optional;

public interface BookJournalService {

    Optional<BookJournalDTO> getByBookId(Long bookId);

    void save(Long bookId, BookJournalSaveRequestDTO requestDTO);
}
