package com.example.bookblog.domain.books.converter;

import com.example.bookblog.domain.books.dto.BookJournalDTO;
import com.example.bookblog.domain.books.dto.BookJournalSaveRequestDTO;
import com.example.bookblog.domain.books.vo.BookJournalVO;
import org.springframework.stereotype.Component;

@Component
public class BookJournalConverter {

    public BookJournalDTO toBookJournalDTO(BookJournalVO bookJournalVO) {
        BookJournalDTO bookJournalDTO = new BookJournalDTO();
        bookJournalDTO.setBookId(bookJournalVO.getBookId());
        bookJournalDTO.setSelectionReason(bookJournalVO.getSelectionReason());
        bookJournalDTO.setKeyPoints(bookJournalVO.getKeyPoints());
        bookJournalDTO.setImpressivePart(bookJournalVO.getImpressivePart());
        bookJournalDTO.setPracticalApplied(bookJournalVO.getPracticalApplied());
        bookJournalDTO.setRecommendedFor(bookJournalVO.getRecommendedFor());
        bookJournalDTO.setDrawbacks(bookJournalVO.getDrawbacks());
        bookJournalDTO.setCreatedAt(bookJournalVO.getCreatedAt());
        bookJournalDTO.setUpdatedAt(bookJournalVO.getUpdatedAt());
        return bookJournalDTO;
    }

    public BookJournalVO toBookJournalVO(Long bookId, BookJournalSaveRequestDTO requestDTO) {
        BookJournalVO bookJournalVO = new BookJournalVO();
        bookJournalVO.setBookId(bookId);
        bookJournalVO.setSelectionReason(trim(requestDTO.getSelectionReason()));
        bookJournalVO.setKeyPoints(trim(requestDTO.getKeyPoints()));
        bookJournalVO.setImpressivePart(trim(requestDTO.getImpressivePart()));
        bookJournalVO.setPracticalApplied(trim(requestDTO.getPracticalApplied()));
        bookJournalVO.setRecommendedFor(trim(requestDTO.getRecommendedFor()));
        bookJournalVO.setDrawbacks(trim(requestDTO.getDrawbacks()));
        return bookJournalVO;
    }

    private String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
