package com.example.bookblog.domain.books.controller;

import com.example.bookblog.common.exception.BookNotFoundException;
import com.example.bookblog.domain.auth.AuthSessionConst;
import com.example.bookblog.domain.auth.enums.UserRole;
import com.example.bookblog.domain.auth.model.SessionUser;
import com.example.bookblog.common.model.PagedResult;
import com.example.bookblog.domain.books.converter.BookConverter;
import com.example.bookblog.domain.books.dto.BookDTO;
import com.example.bookblog.domain.books.dto.BookDetailResponseDTO;
import com.example.bookblog.domain.books.dto.BookJournalSaveRequestDTO;
import com.example.bookblog.domain.books.dto.BookPageDTO;
import com.example.bookblog.domain.books.service.BookJournalService;
import com.example.bookblog.domain.books.service.BookService;
import com.example.bookblog.domain.posts.service.PostService;
import com.example.bookblog.domain.tags.service.TagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.SessionAttribute;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

import static org.springframework.http.HttpStatus.FORBIDDEN;

@RestController
@RequestMapping("/api/books")
public class BookApiController {

    private final BookService bookService;
    private final BookConverter bookConverter;
    private final PostService postService;
    private final BookJournalService bookJournalService;
    private final TagService tagService;

    public BookApiController(
            BookService bookService,
            BookConverter bookConverter,
            PostService postService,
            BookJournalService bookJournalService,
            TagService tagService
    ) {
        this.bookService = bookService;
        this.bookConverter = bookConverter;
        this.postService = postService;
        this.bookJournalService = bookJournalService;
        this.tagService = tagService;
    }

    @GetMapping
    public BookPageDTO list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String year,
            @RequestParam(defaultValue = "recent") String sort,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size
    ) {
        PagedResult<BookDTO> pagedResult = bookService.getBooks(keyword, category, status, tag, year, sort, page, size);
        String normalizedTagFilter = tagService.toTagFilterValue(tagService.normalizeTagFilters(tag));
        return bookConverter.toBookPageDTO(
                pagedResult.getItems(),
                pagedResult.getPage(),
                pagedResult.getSize(),
                pagedResult.getTotalCount(),
                keyword,
                category,
                status,
                normalizedTagFilter,
                year,
                sort
        );
    }

    @GetMapping("/{id}")
    public BookDetailResponseDTO detail(@PathVariable Long id) {
        BookDTO book = bookService.getById(id)
                .orElseThrow(() -> new BookNotFoundException("해당 도서를 찾을 수 없습니다."));

        BookDetailResponseDTO response = new BookDetailResponseDTO();
        response.setBook(book);
        response.setPosts(postService.getPostsByBook(id, null, 20));
        response.setJournal(bookJournalService.getByBookId(id).orElse(null));
        return response;
    }

    @PostMapping("/{id}/journal")
    public Map<String, Object> saveJournal(
            @PathVariable Long id,
            @RequestBody BookJournalSaveRequestDTO requestDTO,
            @SessionAttribute(value = AuthSessionConst.LOGIN_USER, required = false) SessionUser sessionUser
    ) {
        if (sessionUser == null || sessionUser.getRole() == null) {
            throw new ResponseStatusException(FORBIDDEN, "저널 수정 권한이 없습니다.");
        }
        if (sessionUser.getRole() != UserRole.ADMIN && sessionUser.getRole() != UserRole.EDITOR) {
            throw new ResponseStatusException(FORBIDDEN, "저널 수정 권한이 없습니다.");
        }

        bookService.getById(id).orElseThrow(() -> new BookNotFoundException("해당 도서를 찾을 수 없습니다."));
        bookJournalService.save(id, requestDTO);
        return Map.of("message", "저널이 저장되었습니다.");
    }
}
