package com.example.bookblog.domain.posts.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PostController {

    @GetMapping("/posts")
    public String list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String tag,
            @RequestParam(required = false) String year,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "latest") String sort,
            Model model
    ) {
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        model.addAttribute("type", type == null ? "all" : type);
        model.addAttribute("tag", tag == null ? "all" : tag);
        model.addAttribute("year", year == null ? "all" : year);
        model.addAttribute("sort", sort);
        model.addAttribute("page", Math.max(page, 1));
        return "posts/list";
    }

    @GetMapping("/posts/{slug}")
    public String detail(@PathVariable String slug, Model model) {
        model.addAttribute("slug", slug);
        return "posts/detail";
    }
}
