package com.example.bookblog.domain.admin.controller;

import com.example.bookblog.domain.books.service.BookService;
import com.example.bookblog.domain.posts.dto.PostCreateForm;
import com.example.bookblog.domain.posts.service.PostService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminPostController {

    private final PostService postService;
    private final BookService bookService;

    public AdminPostController(PostService postService, BookService bookService) {
        this.postService = postService;
        this.bookService = bookService;
    }

    @GetMapping("/admin/posts/new")
    public String newPost(Model model) {
        model.addAttribute("postForm", new PostCreateForm());
        model.addAttribute("books", bookService.getRecentBooks(100));
        return "admin/post-form";
    }

    @PostMapping("/admin/posts")
    public String createPost(
            @ModelAttribute("postForm") PostCreateForm form,
            RedirectAttributes redirectAttributes
    ) {
        Long postId = postService.create(form);
        redirectAttributes.addFlashAttribute("message", "리뷰가 등록되었습니다.");
        return "redirect:/admin/posts/new?createdId=" + postId;
    }
}

