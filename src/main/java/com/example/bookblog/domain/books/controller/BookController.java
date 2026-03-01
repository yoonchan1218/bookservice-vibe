package com.example.bookblog.domain.books.controller;

import com.example.bookblog.domain.auth.AuthSessionConst;
import com.example.bookblog.domain.auth.enums.UserRole;
import com.example.bookblog.domain.auth.model.SessionUser;
import com.example.bookblog.domain.books.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttribute;

@Controller
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/books")
    public String list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String year,
            @RequestParam(defaultValue = "recent") String sort,
            @RequestParam(defaultValue = "1") int page,
            Model model
    ) {
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("category", category == null ? "all" : category);
        model.addAttribute("status", status == null ? "all" : status);
        model.addAttribute("tag", tag == null ? "all" : tag);
        model.addAttribute("year", year == null ? "all" : year);
        model.addAttribute("sort", sort);
        model.addAttribute("page", Math.max(page, 1));
        return "books/list";
    }

    @GetMapping("/books/{id}")
    public String detail(
            @PathVariable Long id,
            @SessionAttribute(value = AuthSessionConst.LOGIN_USER, required = false) SessionUser sessionUser,
            Model model
    ) {
        model.addAttribute("bookId", id);
        boolean canEditJournal = sessionUser != null
                && sessionUser.getRole() != null
                && (sessionUser.getRole() == UserRole.ADMIN || sessionUser.getRole() == UserRole.EDITOR);
        model.addAttribute("canEditJournal", canEditJournal);
        return "books/detail";
    }
}
