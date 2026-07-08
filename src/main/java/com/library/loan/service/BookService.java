package com.library.loan.service;

import com.library.loan.dto.BookRequest;
import com.library.loan.exception.ResourceConflictException;
import com.library.loan.exception.ResourceNotFoundException;
import com.library.loan.model.Book;
import com.library.loan.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BookService {

    private final BookRepository bookRepository;

    @Transactional
    public Book addBook(BookRequest request) {
        if (bookRepository.findByIsbn(request.getIsbn()).isPresent()) {
            throw new ResourceConflictException("Book with ISBN " + request.getIsbn() + " already exists.");
        }

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setIsbn(request.getIsbn());
        book.setAvailable(true);
        if (request.getDailyFineRate() != null) {
            book.setDailyFineRate(request.getDailyFineRate());
        }

        return bookRepository.save(book);
    }

    @Transactional(readOnly = true)
    public List<Book> getAllBooks(Boolean available) {
        if (available != null) {
            return bookRepository.findByAvailable(available);
        }
        return bookRepository.findAll();
    }

    @Transactional
    public Book updateFineRate(Long id, BigDecimal newRate) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + id));
        book.setDailyFineRate(newRate);
        return bookRepository.save(book);
    }
}
