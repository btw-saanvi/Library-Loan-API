package com.library.loan.repository;

import com.library.loan.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    int countByBorrowerNameAndReturnedDateIsNull(String borrowerName);

    List<Loan> findByBorrowerNameOrderByLoanDateDesc(String borrowerName);

    @Query("SELECT l FROM Loan l WHERE l.returnedDate IS NULL AND l.dueDate < :currentDate")
    List<Loan> findOverdueLoans(@Param("currentDate") LocalDate currentDate);
    
    // Check if the user currently has the specific book on loan
    boolean existsByBorrowerNameAndBookIdAndReturnedDateIsNull(String borrowerName, Long bookId);
}
