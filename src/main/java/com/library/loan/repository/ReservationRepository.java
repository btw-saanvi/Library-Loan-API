package com.library.loan.repository;

import com.library.loan.model.Reservation;
import com.library.loan.model.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    int countByBorrowerNameAndStatusIn(String borrowerName, List<ReservationStatus> statuses);

    boolean existsByBorrowerNameAndBookIdAndStatus(String borrowerName, Long bookId, ReservationStatus status);

    List<Reservation> findByBookIdAndStatusOrderByReservedAtAsc(Long bookId, ReservationStatus status);
    
    List<Reservation> findByBookIdAndStatusInOrderByReservedAtAsc(Long bookId, List<ReservationStatus> statuses);
}
