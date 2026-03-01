package com.example.bookblog.domain.books.service;

import com.example.bookblog.common.model.PagedResult;
import com.example.bookblog.domain.books.converter.BookConverter;
import com.example.bookblog.domain.books.dto.BookCreateForm;
import com.example.bookblog.domain.books.dto.BookDTO;
import com.example.bookblog.domain.tags.service.TagService;
import com.example.bookblog.domain.books.vo.BookVO;
import com.example.bookblog.repository.books.BookDAO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    private final BookDAO bookDAO;
    private final BookConverter bookConverter;
    private final TagService tagService;

    public BookServiceImpl(BookDAO bookDAO, BookConverter bookConverter, TagService tagService) {
        this.bookDAO = bookDAO;
        this.bookConverter = bookConverter;
        this.tagService = tagService;
    }

    @Override
    @Transactional
    public Long create(BookCreateForm form) {
        BookVO bookVO = bookConverter.toBookVO(form);
        bookDAO.save(bookVO);
        tagService.replaceBookTags(bookVO.getId(), form.getTags());
        return bookVO.getId();
    }

    @Override
    public Optional<BookDTO> getById(Long id) {
        return bookDAO.findById(id)
                .map(bookConverter::toBookDTO)
                .map(this::appendBookTags);
    }

    @Override
    public List<BookDTO> getRecentBooks(int limit) {
        return bookDAO.findRecent(limit).stream()
                .map(bookConverter::toBookDTO)
                .map(this::appendBookTags)
                .toList();
    }

    @Override
    public PagedResult<BookDTO> getBooks(String keyword, String category, String status, String tag, String year, String sort, int page, int size) {
        int safePage = Math.max(page, 1);
        int safeSize = Math.min(Math.max(size, 1), 60);
        int offset = (safePage - 1) * safeSize;
        String normalizedKeyword = keyword == null ? "" : keyword.trim();
        String normalizedSort = bookConverter.resolveSort(normalizedKeyword, sort);
        String normalizedCategory = bookConverter.normalizeCategory(category);
        String normalizedStatus = bookConverter.normalizeStatus(status);
        List<String> normalizedTags = tagService.normalizeTagFilters(tag);
        String normalizedYear = bookConverter.normalizeYearFilter(year);

        List<BookDTO> items = bookDAO.findBooks(
                        normalizedKeyword,
                        normalizedCategory,
                        normalizedStatus,
                        normalizedTags,
                        normalizedYear,
                        normalizedSort,
                        safeSize,
                        offset
                ).stream()
                .map(bookConverter::toBookDTO)
                .map(this::appendBookTags)
                .toList();
        long total = bookDAO.countBooks(normalizedKeyword, normalizedCategory, normalizedStatus, normalizedTags, normalizedYear);
        return new PagedResult<>(items, safePage, safeSize, total);
    }

    private BookDTO appendBookTags(BookDTO bookDTO) {
        if (bookDTO == null || bookDTO.getId() == null) {
            return bookDTO;
        }
        bookDTO.setTags(tagService.getBookTags(bookDTO.getId()));
        return bookDTO;
    }
}
