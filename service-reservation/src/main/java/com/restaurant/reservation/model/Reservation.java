package com.restaurant.reservation.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "reservations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Pas de @ManyToOne : table appartient à un autre service
    @Column(nullable = false)
    private Long tableId;

    // Dénormalisé pour éviter un appel Feign à chaque lecture
    @Column(nullable = false)
    private Integer tableNumber;

    @Column(nullable = false)
    @NotBlank
    private String customerName;

    @Column(nullable = false)
    @Email
    @NotBlank
    private String customerEmail;

    @Column
    private String customerPhone;

    @Column(nullable = false)
    @NotNull
    private LocalDate date;

    @Column(nullable = false)
    @NotNull
    private LocalTime startTime;

    @Column(nullable = false)
    @NotNull
    private LocalTime endTime;

    @Column(nullable = false)
    @NotNull
    @Min(1)
    private Integer numberOfGuests;

    @Column
    private String notes;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ReservationStatus status = ReservationStatus.CONFIRMEE;

    public enum ReservationStatus {
        EN_ATTENTE, CONFIRMEE, ANNULEE, TERMINEE
    }
}
