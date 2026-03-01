package com.example.bookblog.repository.books;

import com.example.bookblog.domain.books.mapper.BookMapper;
import com.example.bookblog.domain.books.vo.BookVO;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class BookDAO {

    private final BookMapper bookMapper;

    public BookDAO(BookMapper bookMapper) {
        this.bookMapper = bookMapper;
    }

    public void save(BookVO bookVO) {
        bookMapper.insert(bookVO);
    }

    public Optional<BookVO> findById(Long id) {
        return bookMapper.findById(id);
    }

    public List<BookVO> findRecent(int limit) {
        return bookMapper.findRecent(limit);
    }

    public List<BookVO> findBooks(String keyword, String category, String status, List<String> tags, String year, String sort, int limit, int offset) {
        int tagCount = tags == null ? 0 : tags.size();
        return bookMapper.findBooks(keyword, category, status, tags, tagCount, year, sort, limit, offset);
    }

    public long countBooks(String keyword, String category, String status, List<String> tags, String year) {
        int tagCount = tags == null ? 0 : tags.size();
        return bookMapper.countBooks(keyword, category, status, tags, tagCount, year);
    }
}
