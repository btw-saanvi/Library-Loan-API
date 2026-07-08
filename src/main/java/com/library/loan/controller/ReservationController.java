package com.library.loan.controller;

import com.library.loan.dto.ActionRequest;
import com.library.loan.model.Loan;
import com.library.loan.model.Reservation;
import com.library.loan.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping("/reservations")
    public ResponseEntity<?> reserveBook(@Valid @RequestBody ActionRequest request) {
        return ResponseEntity.ok(reservationService.reserveBook(request));
    }

    @GetMapping("/books/{id}/reservations")
    public ResponseEntity<List<Reservation>> getReservationsForBook(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.getReservationsForBook(id));
    }

    @DeleteMapping("/reservations/{id}")
    public ResponseEntity<Void> cancelReservation(@PathVariable Long id) {
        reservationService.cancelReservation(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/reservations/{id}/borrow")
    public ResponseEntity<Loan> convertReservationToLoan(@PathVariable Long id) {
        return ResponseEntity.ok(reservationService.convertNotifiedReservationToLoan(id));
    }
}
