package com.example.bookblog.domain.books.service;

import com.example.bookblog.common.model.PagedResult;
import com.example.bookblog.domain.books.dto.BookCreateForm;
import com.example.bookblog.domain.books.dto.BookDTO;

import java.util.List;
import java.util.Optional;

public interface BookService {

    Long create(BookCreateForm form);

    Optional<BookDTO> getById(Long id);

    List<BookDTO> getRecentBooks(int limit);

    PagedResult<BookDTO> getBooks(String keyword, String category, String status, String tag, String year, String sort, int page, int size);
}
