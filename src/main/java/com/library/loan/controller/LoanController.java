package com.library.loan.controller;

import com.library.loan.dto.ActionRequest;
import com.library.loan.model.Loan;
import com.library.loan.service.LoanService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loans")
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @PostMapping
    public ResponseEntity<Loan> borrowBook(@Valid @RequestBody ActionRequest request) {
        return ResponseEntity.ok(loanService.borrowBook(request));
    }

    @PutMapping("/{id}/return")
    public ResponseEntity<Map<String, Object>> returnBook(@PathVariable Long id) {
        BigDecimal fine = loanService.returnBook(id);
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Book returned successfully");
        response.put("fineAmount", fine);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<Loan>> getLoansByBorrower(@RequestParam String borrower) {
        return ResponseEntity.ok(loanService.getLoansByBorrower(borrower));
    }

    @GetMapping("/overdue")
    public ResponseEntity<List<Loan>> getOverdueLoans() {
        return ResponseEntity.ok(loanService.getOverdueLoans());
    }
}
