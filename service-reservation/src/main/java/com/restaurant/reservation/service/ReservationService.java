package com.restaurant.reservation.service;

import com.restaurant.reservation.client.TableClient;
import com.restaurant.reservation.dto.ReservationRequest;
import com.restaurant.reservation.dto.ReservationResponse;
import com.restaurant.reservation.dto.TableDto;
import com.restaurant.reservation.event.ReservationCreatedEvent;
import com.restaurant.reservation.exception.ResourceNotFoundException;
import com.restaurant.reservation.exception.TableNotAvailableException;
import com.restaurant.reservation.messaging.ReservationEventPublisher;
import com.restaurant.reservation.model.Reservation;
import com.restaurant.reservation.repository.ReservationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final TableClient tableClient;
    private final ReservationEventPublisher eventPublisher;

    public List<ReservationResponse> findAll() {
        return reservationRepository.findAll().stream().map(ReservationResponse::from).toList();
    }

    public ReservationResponse findById(Long id) {
        return reservationRepository.findById(id)
                .map(ReservationResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id : " + id));
    }

    public List<ReservationResponse> findByDate(LocalDate date) {
        return reservationRepository.findByDate(date).stream().map(ReservationResponse::from).toList();
    }

    public List<ReservationResponse> findByTable(Long tableId) {
        return reservationRepository.findByTableId(tableId).stream().map(ReservationResponse::from).toList();
    }

    public List<ReservationResponse> findByEmail(String email) {
        return reservationRepository.findByCustomerEmail(email).stream().map(ReservationResponse::from).toList();
    }

    // Retourne les tables disponibles en croisant service-table + réservations locales
    public List<TableDto> findAvailableTables(Integer guests, LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<Long> occupiedIds = reservationRepository.findOccupiedTableIds(date, startTime, endTime);
        return tableClient.getAvailable(guests).stream()
                .filter(t -> !occupiedIds.contains(t.id()))
                .toList();
    }

    @Transactional
    public ReservationResponse create(ReservationRequest request) {
        validateTimeSlot(request.startTime(), request.endTime());

        TableDto table = tableClient.getById(request.tableId());

        if (!table.available()) {
            throw new TableNotAvailableException("La table " + table.number() + " n'est pas disponible");
        }
        if (table.capacity() < request.numberOfGuests()) {
            throw new TableNotAvailableException(
                    "La table " + table.number() + " a une capacité de " + table.capacity()
                    + " personnes, impossible d'accueillir " + request.numberOfGuests() + " convives"
            );
        }

        List<Reservation> conflicts = reservationRepository.findConflicts(
                request.tableId(), request.date(), request.startTime(), request.endTime(), null
        );
        if (!conflicts.isEmpty()) {
            throw new TableNotAvailableException("La table " + table.number() + " est déjà réservée sur ce créneau");
        }

        Reservation reservation = Reservation.builder()
                .tableId(table.id())
                .tableNumber(table.number())
                .customerName(request.customerName())
                .customerEmail(request.customerEmail())
                .customerPhone(request.customerPhone())
                .date(request.date())
                .startTime(request.startTime())
                .endTime(request.endTime())
                .numberOfGuests(request.numberOfGuests())
                .notes(request.notes())
                .build();

        Reservation saved = reservationRepository.save(reservation);

        eventPublisher.publishReservationCreated(new ReservationCreatedEvent(
                saved.getId(), saved.getCustomerName(), saved.getCustomerEmail(),
                saved.getCustomerPhone(), saved.getTableNumber(), saved.getDate(),
                saved.getStartTime(), saved.getEndTime(), saved.getNumberOfGuests()
        ));

        return ReservationResponse.from(saved);
    }

    @Transactional
    public ReservationResponse update(Long id, ReservationRequest request) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id : " + id));

        if (reservation.getStatus() == Reservation.ReservationStatus.ANNULEE) {
            throw new IllegalArgumentException("Impossible de modifier une réservation annulée");
        }

        validateTimeSlot(request.startTime(), request.endTime());

        TableDto table = tableClient.getById(request.tableId());

        if (table.capacity() < request.numberOfGuests()) {
            throw new TableNotAvailableException(
                    "La table " + table.number() + " a une capacité de " + table.capacity() + " personnes"
            );
        }

        List<Reservation> conflicts = reservationRepository.findConflicts(
                request.tableId(), request.date(), request.startTime(), request.endTime(), id
        );
        if (!conflicts.isEmpty()) {
            throw new TableNotAvailableException("La table " + table.number() + " est déjà réservée sur ce créneau");
        }

        reservation.setTableId(table.id());
        reservation.setTableNumber(table.number());
        reservation.setCustomerName(request.customerName());
        reservation.setCustomerEmail(request.customerEmail());
        reservation.setCustomerPhone(request.customerPhone());
        reservation.setDate(request.date());
        reservation.setStartTime(request.startTime());
        reservation.setEndTime(request.endTime());
        reservation.setNumberOfGuests(request.numberOfGuests());
        reservation.setNotes(request.notes());

        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationResponse updateStatus(Long id, Reservation.ReservationStatus status) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id : " + id));
        reservation.setStatus(status);
        return ReservationResponse.from(reservationRepository.save(reservation));
    }

    @Transactional
    public void cancel(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation introuvable avec l'id : " + id));
        reservation.setStatus(Reservation.ReservationStatus.ANNULEE);
        reservationRepository.save(reservation);
    }

    private void validateTimeSlot(LocalTime startTime, LocalTime endTime) {
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("L'heure de fin doit être après l'heure de début");
        }
    }
}
