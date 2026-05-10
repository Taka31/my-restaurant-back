package com.restaurant.reservation.repository;

import com.restaurant.reservation.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    List<Reservation> findByDate(LocalDate date);

    List<Reservation> findByTableId(Long tableId);

    List<Reservation> findByCustomerEmail(String email);

    List<Reservation> findByStatus(Reservation.ReservationStatus status);

    @Query("""
        SELECT r FROM Reservation r
        WHERE r.tableId = :tableId
        AND r.date = :date
        AND r.status <> 'ANNULEE'
        AND r.startTime < :endTime
        AND r.endTime > :startTime
        AND (:excludeId IS NULL OR r.id <> :excludeId)
        """)
    List<Reservation> findConflicts(
            @Param("tableId") Long tableId,
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime,
            @Param("excludeId") Long excludeId
    );

    @Query("""
        SELECT DISTINCT r.tableId FROM Reservation r
        WHERE r.date = :date
        AND r.status <> 'ANNULEE'
        AND r.startTime < :endTime
        AND r.endTime > :startTime
        """)
    List<Long> findOccupiedTableIds(
            @Param("date") LocalDate date,
            @Param("startTime") LocalTime startTime,
            @Param("endTime") LocalTime endTime
    );
}
