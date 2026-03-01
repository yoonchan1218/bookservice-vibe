package com.example.bookblog.domain.admin.controller;

import com.example.bookblog.domain.books.dto.BookCreateForm;
import com.example.bookblog.domain.books.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminBookController {

    private final BookService bookService;

    public AdminBookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/admin/books/new")
    public String newBook(Model model) {
        model.addAttribute("bookForm", new BookCreateForm());
        return "admin/book-form";
    }

    @PostMapping("/admin/books")
    public String createBook(
            @ModelAttribute("bookForm") BookCreateForm form,
            RedirectAttributes redirectAttributes
    ) {
        Long bookId = bookService.create(form);
        redirectAttributes.addFlashAttribute("message", "도서가 등록되었습니다.");
        return "redirect:/books/" + bookId;
    }
}

