package com.example.library.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "loans")
public class Loan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Book book;

    @ManyToOne
    private Visitor visitor;

    @Column(nullable = false)
    private LocalDate borrowDate;

    private LocalDate returnDate;

    @Column(nullable = false)
    private Boolean returned = false;

    public Loan(){
    }

    public Loan(Book book, Visitor visitor, LocalDate borrowDate){
        this.book = book;
        this.visitor = visitor;
        this.borrowDate = borrowDate != null ? borrowDate : LocalDate.now();
    }

    public Long getId(){return id;}
    public void setId(Long id) {this.id = id;}

    public Book getBook() {return book;}
    public void setBook(Book book) {this.book = book;}

    public Visitor getVisitor() {return visitor;}
    public void setVisitor(Visitor visitor) {this.visitor = visitor;}

    public LocalDate getBorrowDate() {return borrowDate;}
    public void setBorrowDate(LocalDate borrowDate) {this.borrowDate = borrowDate;}

    public LocalDate getReturnDate() {return returnDate;}
    public void setReturnDate(LocalDate returnDate) {this.returnDate = returnDate;}

    public Boolean getReturned(){return returned;}
    public void setReturned(Boolean returned) {this.returned = returned;}
}
