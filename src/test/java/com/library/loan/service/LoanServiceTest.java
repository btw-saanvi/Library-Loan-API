package com.library.loan.service;

import com.library.loan.dto.ActionRequest;
import com.library.loan.exception.BusinessRuleViolationException;
import com.library.loan.model.Book;
import com.library.loan.model.Loan;
import com.library.loan.model.Reservation;
import com.library.loan.model.ReservationStatus;
import com.library.loan.repository.BookRepository;
import com.library.loan.repository.LoanRepository;
import com.library.loan.repository.ReservationRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private ReservationRepository reservationRepository;

    @InjectMocks
    private LoanService loanService;

    @Test
    public void borrowBook_Success() {
        ActionRequest request = new ActionRequest();
        request.setBookId(1L);
        request.setBorrowerName("John");

        Book book = new Book();
        book.setId(1L);
        book.setAvailable(true);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.countByBorrowerNameAndReturnedDateIsNull("John")).thenReturn(0);
        when(loanRepository.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));

        Loan loan = loanService.borrowBook(request);

        assertNotNull(loan);
        assertFalse(book.isAvailable());
        assertEquals("John", loan.getBorrowerName());
        assertNotNull(loan.getLoanDate());
        assertNotNull(loan.getDueDate());
    }

    @Test
    public void borrowBook_Unavailable_ThrowsException() {
        ActionRequest request = new ActionRequest();
        request.setBookId(1L);

        Book book = new Book();
        book.setId(1L);
        book.setAvailable(false);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        assertThrows(BusinessRuleViolationException.class, () -> loanService.borrowBook(request));
    }

    @Test
    public void borrowBook_MaxLimit_ThrowsException() {
        ActionRequest request = new ActionRequest();
        request.setBookId(1L);
        request.setBorrowerName("John");

        Book book = new Book();
        book.setId(1L);
        book.setAvailable(true);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.countByBorrowerNameAndReturnedDateIsNull("John")).thenReturn(3);

        assertThrows(BusinessRuleViolationException.class, () -> loanService.borrowBook(request));
    }

    @Test
    public void returnBook_NoFine_NoReservations() {
        Book book = new Book();
        book.setId(1L);
        book.setAvailable(false);
        book.setDailyFineRate(BigDecimal.TEN);

        Loan loan = new Loan();
        loan.setId(10L);
        loan.setBook(book);
        loan.setDueDate(LocalDate.now().plusDays(2)); // not overdue
        loan.setReturnedDate(null);

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(reservationRepository.findByBookIdAndStatusOrderByReservedAtAsc(1L, ReservationStatus.PENDING)).thenReturn(Collections.emptyList());

        BigDecimal fine = loanService.returnBook(10L);

        assertEquals(BigDecimal.ZERO, fine);
        assertTrue(book.isAvailable());
        assertNotNull(loan.getReturnedDate());
    }

    @Test
    public void returnBook_WithFine_WithReservations() {
        Book book = new Book();
        book.setId(1L);
        book.setAvailable(false);
        book.setDailyFineRate(BigDecimal.TEN);

        Loan loan = new Loan();
        loan.setId(10L);
        loan.setBook(book);
        loan.setDueDate(LocalDate.now().minusDays(5)); // 5 days overdue
        loan.setReturnedDate(null);

        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setBorrowerName("Jane");
        reservation.setStatus(ReservationStatus.PENDING);

        when(loanRepository.findById(10L)).thenReturn(Optional.of(loan));
        when(reservationRepository.findByBookIdAndStatusOrderByReservedAtAsc(1L, ReservationStatus.PENDING))
                .thenReturn(Collections.singletonList(reservation));

        BigDecimal fine = loanService.returnBook(10L);

        assertEquals(BigDecimal.valueOf(50), fine);
        assertFalse(book.isAvailable()); // stays false for next person
        assertEquals(ReservationStatus.NOTIFIED, reservation.getStatus());
        assertNotNull(loan.getReturnedDate());
    }
}
