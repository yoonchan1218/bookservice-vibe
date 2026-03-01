package com.example.bookblog.common.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class ErrorPageController {

    @GetMapping("/error/403")
    public String forbidden(
            @RequestParam(required = false) String from,
            Model model
    ) {
        model.addAttribute("deniedPath", from == null ? "" : from);
        return "error/403";
    }
}
