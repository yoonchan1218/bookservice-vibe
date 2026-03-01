package com.example.bookblog.domain.comments.controller;

import com.example.bookblog.domain.comments.dto.CommentCreateForm;
import com.example.bookblog.domain.comments.service.CommentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @PostMapping("/comments")
    public String create(
            @ModelAttribute CommentCreateForm form,
            RedirectAttributes redirectAttributes
    ) {
        if (form.getPostId() == null || form.getRedirectSlug() == null || form.getRedirectSlug().isBlank()) {
            redirectAttributes.addFlashAttribute("message", "댓글 등록 대상 리뷰를 찾을 수 없습니다.");
            return "redirect:/posts";
        }

        commentService.create(form);
        redirectAttributes.addFlashAttribute("message", "댓글이 등록되었습니다.");
        return "redirect:/posts/" + form.getRedirectSlug();
    }
}
