package com.library.loan.controller;

import com.library.loan.dto.BookRequest;
import com.library.loan.dto.FineRateUpdateRequest;
import com.library.loan.model.Book;
import com.library.loan.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    @PostMapping
    public ResponseEntity<Book> addBook(@Valid @RequestBody BookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.addBook(request));
    }

    @GetMapping
    public ResponseEntity<List<Book>> getAllBooks(@RequestParam(required = false) Boolean available) {
        return ResponseEntity.ok(bookService.getAllBooks(available));
    }

    @PutMapping("/{id}/fine")
    public ResponseEntity<Book> updateFineRate(@PathVariable Long id, @Valid @RequestBody FineRateUpdateRequest request) {
        return ResponseEntity.ok(bookService.updateFineRate(id, request.getDailyFineRate()));
    }
}
