package com.restaurant.reservation.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservationRequest(

        @NotNull(message = "L'identifiant de la table est obligatoire")
        Long tableId,

        @NotBlank(message = "Le nom du client est obligatoire")
        String customerName,

        @NotBlank(message = "L'email du client est obligatoire")
        @Email(message = "Format d'email invalide")
        String customerEmail,

        String customerPhone,

        @NotNull(message = "La date est obligatoire")
        @FutureOrPresent(message = "La date doit être aujourd'hui ou dans le futur")
        LocalDate date,

        @NotNull(message = "L'heure de début est obligatoire")
        @JsonFormat(pattern = "HH:mm")
        LocalTime startTime,

        @NotNull(message = "L'heure de fin est obligatoire")
        @JsonFormat(pattern = "HH:mm")
        LocalTime endTime,

        @NotNull(message = "Le nombre de convives est obligatoire")
        @Min(value = 1, message = "Il faut au moins 1 convive")
        Integer numberOfGuests,

        String notes
) {}
