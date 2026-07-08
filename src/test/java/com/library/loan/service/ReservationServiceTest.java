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

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private LoanService loanService;

    @InjectMocks
    private ReservationService reservationService;

    @Test
    public void reserveBook_Available_AutoBorrow() {
        ActionRequest request = new ActionRequest();
        request.setBookId(1L);
        request.setBorrowerName("John");

        Book book = new Book();
        book.setId(1L);
        book.setAvailable(true);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanService.borrowBook(request)).thenReturn(new Loan());

        Map<String, Object> result = reservationService.reserveBook(request);

        assertTrue(result.containsKey("loan"));
        assertEquals("Book was available and automatically borrowed.", result.get("message"));
    }

    @Test
    public void reserveBook_Unavailable_AddToQueue() {
        ActionRequest request = new ActionRequest();
        request.setBookId(1L);
        request.setBorrowerName("John");

        Book book = new Book();
        book.setId(1L);
        book.setAvailable(false);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(reservationRepository.countByBorrowerNameAndStatusIn(eq("John"), any())).thenReturn(0);
        when(loanRepository.existsByBorrowerNameAndBookIdAndReturnedDateIsNull("John", 1L)).thenReturn(false);
        when(reservationRepository.existsByBorrowerNameAndBookIdAndStatus("John", 1L, ReservationStatus.PENDING)).thenReturn(false);
        
        Reservation savedReservation = new Reservation();
        savedReservation.setStatus(ReservationStatus.PENDING);
        when(reservationRepository.save(any(Reservation.class))).thenReturn(savedReservation);
        when(reservationRepository.findByBookIdAndStatusOrderByReservedAtAsc(1L, ReservationStatus.PENDING)).thenReturn(Collections.emptyList());

        Map<String, Object> result = reservationService.reserveBook(request);

        assertTrue(result.containsKey("reservation"));
        assertEquals(0L, result.get("queuePosition"));
    }

    @Test
    public void reserveBook_MaxReservationsLimit() {
        ActionRequest request = new ActionRequest();
        request.setBookId(1L);
        request.setBorrowerName("John");

        Book book = new Book();
        book.setId(1L);
        book.setAvailable(false);

        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(reservationRepository.countByBorrowerNameAndStatusIn(eq("John"), any())).thenReturn(3);

        assertThrows(BusinessRuleViolationException.class, () -> reservationService.reserveBook(request));
    }

    @Test
    public void convertNotifiedReservationToLoan_Success() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setBorrowerName("Jane");
        reservation.setStatus(ReservationStatus.NOTIFIED);

        Book book = new Book();
        book.setId(1L);
        book.setAvailable(false); // already false because it was reserved for Jane
        reservation.setBook(book);

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));
        when(loanRepository.countByBorrowerNameAndReturnedDateIsNull("Jane")).thenReturn(0);
        when(loanRepository.save(any(Loan.class))).thenAnswer(i -> i.getArgument(0));

        Loan loan = reservationService.convertNotifiedReservationToLoan(100L);

        assertNotNull(loan);
        assertEquals("Jane", loan.getBorrowerName());
        assertEquals(ReservationStatus.FULFILLED, reservation.getStatus());
        assertFalse(book.isAvailable());
    }

    @Test
    public void convertNotifiedReservationToLoan_WrongStatus() {
        Reservation reservation = new Reservation();
        reservation.setId(100L);
        reservation.setStatus(ReservationStatus.PENDING); // Not NOTIFIED

        when(reservationRepository.findById(100L)).thenReturn(Optional.of(reservation));

        assertThrows(BusinessRuleViolationException.class, () -> reservationService.convertNotifiedReservationToLoan(100L));
    }
}
