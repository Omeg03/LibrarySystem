package com.example.library.service;

import com.example.library.entity.*;
import com.example.library.repository.*;
import org.springframework.stereotype.Service;
import java.util.List;
import java.time.LocalDate;
import java.util.Optional;

@Service
public class LibraryService {
    private final BookRepository bookRep;
    private final VisitorRepository visitorRep;
    private final LoanRepository loanRep;

    public LibraryService(BookRepository bookRep, VisitorRepository visitorRep,LoanRepository loanRep){
        this.bookRep = bookRep;
        this.visitorRep = visitorRep;
        this.loanRep = loanRep;
    }

    // for books
    public Book addBook(Book newBook){
        newBook.setAmount(newBook.getAmount());
        Optional<Book> existingBook = bookRep.findByTitleIgnoreCaseAndAuthorIgnoreCaseAndYear(newBook.getTitle(), newBook.getAuthor(), newBook.getYear());

        if(existingBook.isPresent()){
            Book book = existingBook.get();

            Integer oldAmount = book.getAmount() == null ? 0 : book.getAmount();
            Integer newAmount = newBook.getAmount() == null ? 1 : newBook.getAmount();

            book.setAmount(oldAmount + newAmount);
            return bookRep.save(book);
        }
        return bookRep.save(newBook);
    }

    public List<Book> searchBook(String text){
        if(text == null || text.isBlank()){
            return bookRep.findAll();
        }
        String searchText = text.trim();
        return bookRep.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(searchText, searchText);
    }

    public List<Book> getAllBooks(){
        return bookRep.findAll();
    }
    public Book getBook(Long id){
        return bookRep.findById(id).orElseThrow(()-> new RuntimeException("Book not found"));
    }
    public void deleteBook(Long id){
        bookRep.deleteById(id);
    }

    // for visitors
    public Visitor addVisitor(Visitor visitor){
        String email = visitor.getEmail();
        if(email == null || email.isBlank()){
            throw new RuntimeException("Pls enter email");
        }
        email = email.trim().toLowerCase();

        if(!email.endsWith("@gmail.com")){
            throw new RuntimeException("Incorrect email");
        }

        Optional<Visitor> existingVisitor = visitorRep.findByEmail(visitor.getEmail());

        if(existingVisitor.isPresent()){
            throw new RuntimeException("This visitor with this email already exists");
        }

        return visitorRep.save(visitor);
    }

    public List<Visitor> searchVisitors(String text) {
        if (text == null || text.isBlank()) {
            return visitorRep.findAll();
        }

        String searchText = text.trim();

        return visitorRep.findByFirstNameContainingIgnoreCaseOrLastNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
                        searchText,
                        searchText,
                        searchText
                );
    }

    public List<Visitor> getAllVisitors(){
        return visitorRep.findAll();
    }

    public Visitor getVisitor(Long id){
        return visitorRep.findById(id).orElseThrow(()-> new RuntimeException("Visitor not found"));
    }

    public void deleteVisitor(Long id){
        visitorRep.deleteById(id);
    }

    // for loans/history
    public Loan borrowBook(Long bookId, Long visitorId, LocalDate borrowDate){
        Book book = bookRep.findById(bookId).orElseThrow(()-> new RuntimeException("Book not found"));
        Visitor visitor = visitorRep.findById(visitorId).orElseThrow(()-> new RuntimeException("Visitor not found"));

        if(book.getAmount() == null || book.getAmount() <= 0){
            throw new RuntimeException("Book is not avaliable");
        }

        book.setAmount(book.getAmount() - 1);
        bookRep.save(book);

        Loan loan = new Loan(book, visitor, borrowDate);
        return loanRep.save(loan);
    }

    public Loan returnBook(Long loanId){
        Loan loan = loanRep.findById(loanId).orElseThrow(()->new RuntimeException("Loan not found"));
        if(loan.getReturned()){
            throw new RuntimeException("Loan is already returned");
        }

        loan.setReturned(true);
        loan.setReturnDate(LocalDate.now());

        Book book = loan.getBook();
        book.setAmount(book.getAmount() + 1);
        bookRep.save(book);

        return loanRep.save(loan);
    }

    public List<Loan> getHistory(){
        return loanRep.findAll();
    }

    public List<Loan> getActiveLoans() {
        return loanRep.findByReturnedFalse();
    }

}
