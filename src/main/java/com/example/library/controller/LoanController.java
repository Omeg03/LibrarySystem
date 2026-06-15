package com.example.library.controller;

import com.example.library.entity.Loan;
import com.example.library.service.LibraryService;
import com.example.library.dto.BorrowRequest;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {
    private final LibraryService libraryService;

    public LoanController(LibraryService libraryService){
        this.libraryService = libraryService;
    }

    @PostMapping("/borrow")
    public Loan borrowBook(@RequestBody BorrowRequest request){
        return libraryService.borrowBook(request.getBookId(), request.getVisitorId(), request.getBorrowDate());
    }

    @PostMapping("/return/{loanId}")
    public Loan returnBook(@PathVariable Long loanId){
        return libraryService.returnBook(loanId);
    }

    @GetMapping("/history")
    public List<Loan> getHistory(){
        return libraryService.getHistory();
    }
}
