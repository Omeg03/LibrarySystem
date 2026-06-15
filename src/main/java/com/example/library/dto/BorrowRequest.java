package com.example.library.dto;

import java.time.LocalDate;

public class BorrowRequest {
    private Long bookId;
    private Long visitorId;
    private LocalDate borrowDate;

    public Long getBookId(){return bookId;}
    public void setBookId(Long bookId) {this.bookId = bookId;}

    public Long getVisitorId() {return visitorId;}
    public void setVisitorId(Long visitorId) {this.visitorId = visitorId;}

    public LocalDate getBorrowDate() {return borrowDate;}
    public void setBorrowDate(LocalDate borrowDate) {this.borrowDate = borrowDate;}
}
