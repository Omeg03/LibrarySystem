package com.example.library.controller;

import com.example.library.entity.Book;
import com.example.library.service.LibraryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {
    private final LibraryService libraryService;

    public BookController(LibraryService libraryService){
        this.libraryService = libraryService;
    }

    @PostMapping
    public Book addBook(@RequestBody Book book){
        return libraryService.addBook(book);
    }

    @GetMapping
    public List<Book> getAllBooks(){
        return libraryService.getAllBooks();
    }

    @GetMapping("/{id}")
    public Book getBook(@PathVariable Long id){
        return libraryService.getBook(id);
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id){
        libraryService.deleteBook(id);
    }
}