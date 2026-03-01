package com.example.bookblog.domain.tags.controller;

import com.example.bookblog.domain.tags.dto.TagSuggestionDTO;
import com.example.bookblog.domain.tags.service.TagService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tags")
public class TagApiController {

    private final TagService tagService;

    public TagApiController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping
    public List<TagSuggestionDTO> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "8") int limit
    ) {
        return tagService.getTagSuggestions(keyword, limit);
    }
}
