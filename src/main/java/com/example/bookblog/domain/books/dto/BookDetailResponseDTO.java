package com.example.bookblog.domain.books.dto;

import com.example.bookblog.domain.posts.dto.PostDTO;

import java.util.ArrayList;
import java.util.List;

public class BookDetailResponseDTO {

    private BookDTO book;
    private List<PostDTO> posts = new ArrayList<>();
    private BookJournalDTO journal;

    public BookDTO getBook() {
        return book;
    }

    public void setBook(BookDTO book) {
        this.book = book;
    }

    public List<PostDTO> getPosts() {
        return posts;
    }

    public void setPosts(List<PostDTO> posts) {
        this.posts = posts;
    }

    public BookJournalDTO getJournal() {
        return journal;
    }

    public void setJournal(BookJournalDTO journal) {
        this.journal = journal;
    }
}
