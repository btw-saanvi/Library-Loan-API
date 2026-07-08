package com.library.loan.service;

import com.library.loan.dto.ActionRequest;
import com.library.loan.exception.BusinessRuleViolationException;
import com.library.loan.exception.ResourceNotFoundException;
import com.library.loan.model.Book;
import com.library.loan.model.Loan;
import com.library.loan.model.Reservation;
import com.library.loan.model.ReservationStatus;
import com.library.loan.repository.BookRepository;
import com.library.loan.repository.LoanRepository;
import com.library.loan.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;
    
    @org.springframework.context.annotation.Lazy
    private final LoanService loanService;

    @Transactional
    public Map<String, Object> reserveBook(ActionRequest request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.getBookId()));

        if (book.isAvailable()) {
            Loan loan = loanService.borrowBook(request);
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Book was available and automatically borrowed.");
            response.put("loan", loan);
            return response;
        }

        // Check limits
        int activeReservations = reservationRepository.countByBorrowerNameAndStatusIn(
                request.getBorrowerName(), Arrays.asList(ReservationStatus.PENDING, ReservationStatus.NOTIFIED));
        if (activeReservations >= 3) {
            throw new BusinessRuleViolationException("Borrower has reached the maximum limit of 3 active reservations.");
        }

        if (loanRepository.existsByBorrowerNameAndBookIdAndReturnedDateIsNull(request.getBorrowerName(), book.getId())) {
            throw new BusinessRuleViolationException("Borrower already has this book on loan.");
        }

        if (reservationRepository.existsByBorrowerNameAndBookIdAndStatus(request.getBorrowerName(), book.getId(), ReservationStatus.PENDING)) {
            throw new BusinessRuleViolationException("Borrower already has a pending reservation for this book.");
        }

        Reservation reservation = new Reservation();
        reservation.setBook(book);
        reservation.setBorrowerName(request.getBorrowerName());
        reservation.setReservedAt(LocalDateTime.now());
        reservation.setStatus(ReservationStatus.PENDING);

        Reservation saved = reservationRepository.save(reservation);

        long position = reservationRepository.findByBookIdAndStatusOrderByReservedAtAsc(book.getId(), ReservationStatus.PENDING).size();

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Book is unavailable. Added to waitlist.");
        response.put("reservation", saved);
        response.put("queuePosition", position);
        return response;
    }

    @Transactional(readOnly = true)
    public List<Reservation> getReservationsForBook(Long bookId) {
        return reservationRepository.findByBookIdAndStatusInOrderByReservedAtAsc(
                bookId, Arrays.asList(ReservationStatus.PENDING, ReservationStatus.NOTIFIED));
    }

    @Transactional
    public void cancelReservation(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        ReservationStatus oldStatus = reservation.getStatus();
        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);

        if (oldStatus == ReservationStatus.NOTIFIED) {
            loanService.processReservationQueue(reservation.getBook());
        }
    }

    @Transactional
    public Loan convertNotifiedReservationToLoan(Long reservationId) {
        Reservation reservation = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation not found with id: " + reservationId));

        if (reservation.getStatus() != ReservationStatus.NOTIFIED) {
            throw new BusinessRuleViolationException("Only NOTIFIED reservations can be converted to loans.");
        }

        int activeLoans = loanRepository.countByBorrowerNameAndReturnedDateIsNull(reservation.getBorrowerName());
        if (activeLoans >= 3) {
            throw new BusinessRuleViolationException("Borrower has reached the maximum limit of 3 active loans.");
        }

        reservation.setStatus(ReservationStatus.FULFILLED);
        reservationRepository.save(reservation);

        Book book = reservation.getBook();
        book.setAvailable(false);
        bookRepository.save(book);

        Loan loan = new Loan();
        loan.setBook(book);
        loan.setBorrowerName(reservation.getBorrowerName());
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));

        return loanRepository.save(loan);
    }
}
