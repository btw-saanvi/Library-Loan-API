package com.library.loan.service;

import com.library.loan.dto.BookRequest;
import com.library.loan.exception.ResourceConflictException;
import com.library.loan.model.Book;
import com.library.loan.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    public void addBook_Success() {
        BookRequest request = new BookRequest();
        request.setTitle("Effective Java");
        request.setAuthor("Joshua Bloch");
        request.setIsbn("12345");
        request.setDailyFineRate(BigDecimal.valueOf(15));

        when(bookRepository.findByIsbn("12345")).thenReturn(Optional.empty());
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Book book = bookService.addBook(request);

        assertNotNull(book);
        assertEquals("Effective Java", book.getTitle());
        assertEquals("12345", book.getIsbn());
        assertTrue(book.isAvailable());
        assertEquals(BigDecimal.valueOf(15), book.getDailyFineRate());
    }

    @Test
    public void addBook_DuplicateIsbn_ThrowsException() {
        BookRequest request = new BookRequest();
        request.setIsbn("12345");

        when(bookRepository.findByIsbn("12345")).thenReturn(Optional.of(new Book()));

        assertThrows(ResourceConflictException.class, () -> bookService.addBook(request));
    }
}
