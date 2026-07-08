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
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    public Loan borrowBook(ActionRequest request) {
        Book book = bookRepository.findById(request.getBookId())
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + request.getBookId()));

        if (!book.isAvailable()) {
            throw new BusinessRuleViolationException("Book is not available for borrowing.");
        }

        int activeLoans = loanRepository.countByBorrowerNameAndReturnedDateIsNull(request.getBorrowerName());
        if (activeLoans >= 3) {
            throw new BusinessRuleViolationException("Borrower has reached the maximum limit of 3 active loans.");
        }

        book.setAvailable(false);
        bookRepository.save(book);

        Loan loan = new Loan();
        loan.setBook(book);
        loan.setBorrowerName(request.getBorrowerName());
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(14));

        return loanRepository.save(loan);
    }

    @Transactional
    public BigDecimal returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id: " + loanId));

        if (loan.getReturnedDate() != null) {
            throw new BusinessRuleViolationException("Loan is already returned.");
        }

        loan.setReturnedDate(LocalDate.now());
        loanRepository.save(loan);

        BigDecimal fine = calculateFine(loan);

        // Process reservation queue
        Book book = loan.getBook();
        processReservationQueue(book);

        return fine;
    }

    public void processReservationQueue(Book book) {
        List<Reservation> pendingReservations = reservationRepository.findByBookIdAndStatusOrderByReservedAtAsc(book.getId(), ReservationStatus.PENDING);

        if (!pendingReservations.isEmpty()) {
            Reservation nextReservation = pendingReservations.get(0);
            nextReservation.setStatus(ReservationStatus.NOTIFIED);
            reservationRepository.save(nextReservation);
            log.info("[NOTIFICATION] Book \"{}\" is now available for borrower \"{}\"", book.getTitle(), nextReservation.getBorrowerName());
        } else {
            book.setAvailable(true);
            bookRepository.save(book);
        }
    }

    private BigDecimal calculateFine(Loan loan) {
        LocalDate dueDate = loan.getDueDate();
        LocalDate returnedDate = loan.getReturnedDate();

        if (returnedDate.isAfter(dueDate)) {
            long daysOverdue = ChronoUnit.DAYS.between(dueDate, returnedDate);
            return loan.getBook().getDailyFineRate().multiply(BigDecimal.valueOf(daysOverdue));
        }
        return BigDecimal.ZERO;
    }

    @Transactional(readOnly = true)
    public List<Loan> getLoansByBorrower(String borrowerName) {
        return loanRepository.findByBorrowerNameOrderByLoanDateDesc(borrowerName);
    }

    @Transactional(readOnly = true)
    public List<Loan> getOverdueLoans() {
        return loanRepository.findOverdueLoans(LocalDate.now());
    }
}
