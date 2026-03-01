package com.example.bookblog.domain.books.converter;

import com.example.bookblog.domain.books.dto.BookCreateForm;
import com.example.bookblog.domain.books.dto.BookDTO;
import com.example.bookblog.domain.books.dto.BookPageDTO;
import com.example.bookblog.domain.books.enums.BookCategory;
import com.example.bookblog.domain.books.enums.BookReadingStatus;
import com.example.bookblog.domain.books.vo.BookVO;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class BookConverter {

    public BookVO toBookVO(BookCreateForm bookCreateForm) {
        BookVO bookVO = new BookVO();
        bookVO.setTitle(trim(bookCreateForm.getTitle()));
        bookVO.setSubtitle(trim(bookCreateForm.getSubtitle()));
        bookVO.setAuthor(trim(bookCreateForm.getAuthor()));
        bookVO.setPublisher(trim(bookCreateForm.getPublisher()));
        bookVO.setIsbn13(trim(bookCreateForm.getIsbn13()));
        bookVO.setPublishedDate(bookCreateForm.getPublishedDate());
        bookVO.setDescription(trim(bookCreateForm.getDescription()));
        bookVO.setCoverImageUrl(trim(bookCreateForm.getCoverImageUrl()));
        bookVO.setPageCount(bookCreateForm.getPageCount());
        bookVO.setDifficultyLevel(trim(bookCreateForm.getDifficultyLevel()));
        bookVO.setCategory(BookCategory.from(bookCreateForm.getCategory()));
        BookReadingStatus readingStatus = BookReadingStatus.from(bookCreateForm.getReadingStatus());
        bookVO.setReadingStatus(readingStatus);
        bookVO.setRating(bookCreateForm.getRating());
        bookVO.setReadStartDate(bookCreateForm.getReadStartDate());
        bookVO.setReadEndDate(bookCreateForm.getReadEndDate());
        bookVO.setLastReadAt(resolveLastReadAt(bookCreateForm));
        return bookVO;
    }

    public BookDTO toBookDTO(BookVO bookVO) {
        BookDTO bookDTO = new BookDTO();
        bookDTO.setId(bookVO.getId());
        bookDTO.setTitle(bookVO.getTitle());
        bookDTO.setSubtitle(bookVO.getSubtitle());
        bookDTO.setAuthor(bookVO.getAuthor());
        bookDTO.setPublisher(bookVO.getPublisher());
        bookDTO.setIsbn13(bookVO.getIsbn13());
        bookDTO.setPublishedDate(bookVO.getPublishedDate());
        bookDTO.setDescription(bookVO.getDescription());
        bookDTO.setCoverImageUrl(bookVO.getCoverImageUrl());
        bookDTO.setPageCount(bookVO.getPageCount());
        bookDTO.setDifficultyLevel(bookVO.getDifficultyLevel());
        bookDTO.setCategory(bookVO.getCategory());
        bookDTO.setReadingStatus(bookVO.getReadingStatus());
        bookDTO.setRating(bookVO.getRating());
        bookDTO.setRelevanceScore(bookVO.getRelevanceScore());
        bookDTO.setReadStartDate(bookVO.getReadStartDate());
        bookDTO.setReadEndDate(bookVO.getReadEndDate());
        bookDTO.setLastReadAt(bookVO.getLastReadAt());
        bookDTO.setCreatedAt(bookVO.getCreatedAt());
        bookDTO.setUpdatedAt(bookVO.getUpdatedAt());
        return bookDTO;
    }

    public BookPageDTO toBookPageDTO(
            List<BookDTO> items,
            int page,
            int size,
            long totalItems,
            String keyword,
            String category,
            String status,
            String tag,
            String year,
            String sort
    ) {
        BookPageDTO bookPageDTO = new BookPageDTO();
        bookPageDTO.setItems(items);
        bookPageDTO.setPage(page);
        bookPageDTO.setSize(size);
        bookPageDTO.setTotalItems(totalItems);
        int totalPages = (int) Math.ceil(totalItems / (double) size);
        bookPageDTO.setTotalPages(Math.max(totalPages, 1));
        bookPageDTO.setHasPrev(page > 1);
        bookPageDTO.setHasNext(page < bookPageDTO.getTotalPages());
        bookPageDTO.setKeyword(keyword == null ? "" : keyword);
        bookPageDTO.setCategory(normalizeCategory(category));
        bookPageDTO.setStatus(normalizeStatus(status));
        bookPageDTO.setTag(tag == null ? "all" : tag);
        bookPageDTO.setYear(normalizeYearFilter(year));
        bookPageDTO.setSort(resolveSort(keyword, sort));
        return bookPageDTO;
    }

    public String normalizeSort(String sort) {
        if ("relevance".equalsIgnoreCase(sort)) {
            return "relevance";
        }
        if ("rating".equalsIgnoreCase(sort)) {
            return "rating";
        }
        if ("pages".equalsIgnoreCase(sort)) {
            return "pages";
        }
        return "recent";
    }

    public String normalizeCategory(String category) {
        if (category == null || category.isBlank() || "all".equalsIgnoreCase(category)) {
            return "all";
        }
        return BookCategory.from(category).name();
    }

    public String normalizeStatus(String status) {
        if (status == null || status.isBlank() || "all".equalsIgnoreCase(status)) {
            return "all";
        }
        return BookReadingStatus.from(status).name();
    }

    public String normalizeYearFilter(String year) {
        if (year == null || year.isBlank() || "all".equalsIgnoreCase(year)) {
            return "all";
        }
        String trimmed = year.trim();
        if (!trimmed.matches("\\d{4}")) {
            return "all";
        }
        return trimmed;
    }

    public String resolveSort(String keyword, String sort) {
        String normalizedSort = normalizeSort(sort);
        if (keyword != null && !keyword.isBlank() && "recent".equals(normalizedSort)) {
            return "relevance";
        }
        return normalizedSort;
    }

    private LocalDateTime resolveLastReadAt(BookCreateForm bookCreateForm) {
        if (bookCreateForm.getReadEndDate() != null) {
            return bookCreateForm.getReadEndDate().atStartOfDay();
        }
        if (bookCreateForm.getReadStartDate() != null) {
            return bookCreateForm.getReadStartDate().atStartOfDay();
        }
        return LocalDateTime.now();
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
