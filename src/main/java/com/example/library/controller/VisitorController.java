package com.example.library.controller;

import com.example.library.entity.Visitor;
import com.example.library.service.LibraryService;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/visitors")
public class VisitorController {
    private final LibraryService libraryService;

    public VisitorController(LibraryService libraryService){
        this.libraryService = libraryService;
    }

    @PostMapping
    public Visitor addVisitor(@RequestBody Visitor visitor){
        return libraryService.addVisitor(visitor);
    }

    @GetMapping
    public List<Visitor> getAllVisitors(){
        return libraryService.getAllVisitors();
    }

    @GetMapping("/{id}")
    public Visitor getVisitor(@PathVariable Long id){
        return libraryService.getVisitor(id);
    }

    @DeleteMapping("/{id}")
    public void deleteVisitor(@PathVariable Long id){
        libraryService.deleteVisitor(id);
    }
}
