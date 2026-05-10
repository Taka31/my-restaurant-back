package com.restaurant.notification.event;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationCreatedEvent(
        Long reservationId,
        String customerName,
        String customerEmail,
        String customerPhone,
        Integer tableNumber,
        LocalDate date,
        LocalTime startTime,
        LocalTime endTime,
        Integer numberOfGuests
) {}
