package com.example.bookblog.common.exception.handler;

import com.example.bookblog.common.exception.BookNotFoundException;
import com.example.bookblog.common.exception.PostNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BookNotFoundException.class)
    public Object handleBookNotFound(BookNotFoundException e, HttpServletRequest request) {
        return handleNotFound(e.getMessage(), request);
    }

    @ExceptionHandler(PostNotFoundException.class)
    public Object handlePostNotFound(PostNotFoundException e, HttpServletRequest request) {
        return handleNotFound(e.getMessage(), request);
    }

    private Object handleNotFound(String message, HttpServletRequest request) {
        String requestUri = request.getRequestURI();
        if (requestUri.startsWith("/api/")) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of(
                            "status", 404,
                            "message", message
                    ));
        }

        ModelAndView modelAndView = new ModelAndView("error/404");
        modelAndView.setStatus(HttpStatus.NOT_FOUND);
        modelAndView.addObject("deniedPath", requestUri);
        return modelAndView;
    }
}
