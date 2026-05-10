package com.restaurant.reservation.dto;

import com.restaurant.reservation.model.Reservation;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationResponse(
        Long id,
        Long tableId,
        Integer tableNumber,
        String customerName,
        String customerEmail,
        String customerPhone,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        Integer numberOfGuests,
        String notes,
        Reservation.ReservationStatus status
) {
    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getId(),
                r.getTableId(),
                r.getTableNumber(),
                r.getCustomerName(),
                r.getCustomerEmail(),
                r.getCustomerPhone(),
                r.getDate(),
                r.getStartTime(),
                r.getEndTime(),
                r.getNumberOfGuests(),
                r.getNotes(),
                r.getStatus()
        );
    }
}
