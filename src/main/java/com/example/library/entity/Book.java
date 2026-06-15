package com.example.library.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    private Integer year;

    @Column(nullable = false)
    private Integer amount = 1;

    @Column(nullable = false)
    private Boolean available = true;

    public Book(){
    }

    public Book(String title, String author, Integer year, Integer amount){
        this.title = title;
        this.author = author;
        this.year = year;
        setAmount(amount);
    }

    public Long getId(){return id;}
    public void setId(Long id){this.id = id;}

    public String getTitle(){return title;}
    public void setTitle(String title){this.title = title;}

    public String getAuthor(){return author;}
    public void setAuthor(String author){this.author = author;}

    public Integer getYear() {return year;}
    public void setYear(Integer year) {this.year = year;}

    public Integer getAmount() {return amount;}
    public void setAmount(Integer amount) {
        if(amount == null){
            amount = 1;
        }
        if(amount < 0){
            amount = 0;
        }
        this.amount = amount;
        this.available = amount > 0;
    }

    public Boolean getAvailable(){return available;}
    public void setAvailable(Boolean available) {this.available = available;}
}
