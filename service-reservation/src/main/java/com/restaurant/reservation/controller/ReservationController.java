package com.restaurant.reservation.controller;

import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.dto.TableDto;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.service.ReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
public class ReservationController {

    private final ReservationService reservationService;

    @GetMapping
    public List<ReservationResponse> getAll() {
        return reservationService.findAll();
    }

    @GetMapping("/{id}")
    public ReservationResponse getById(@PathVariable Long id) {
        return reservationService.findById(id);
    }

    @GetMapping("/par-date")
    public List<ReservationResponse> getByDate(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date
    ) {
        return reservationService.findByDate(date);
    }

    @GetMapping("/par-table/{tableId}")
    public List<ReservationResponse> getByTable(@PathVariable Long tableId) {
        return reservationService.findByTable(tableId);
    }

    @GetMapping("/par-client")
    public List<ReservationResponse> getByEmail(@RequestParam String email) {
        return reservationService.findByEmail(email);
    }

    @GetMapping("/tables-disponibles")
    public List<TableDto> getAvailableTables(
            @RequestParam Integer convives,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime debut,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime fin
    ) {
        return reservationService.findAvailableTables(convives, date, debut, fin);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@Valid @RequestBody ReservationRequest request) {
        return reservationService.create(request);
    }

    @PutMapping("/{id}")
    public ReservationResponse update(@PathVariable Long id, @Valid @RequestBody ReservationRequest request) {
        return reservationService.update(id, request);
    }

    @PatchMapping("/{id}/statut")
    public ReservationResponse updateStatus(
            @PathVariable Long id,
            @RequestParam Reservation.ReservationStatus statut
    ) {
        return reservationService.updateStatus(id, statut);
    }

    @PatchMapping("/{id}/annuler")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable Long id) {
        reservationService.cancel(id);
    }
}
