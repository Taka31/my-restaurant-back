package com.restaurant.table.dto;

import com.restaurant.table.model.RestaurantTable;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record TableRequest(

        @NotNull(message = "Le numéro de table est obligatoire")
        @Min(value = 1, message = "Le numéro de table doit être positif")
        Integer number,

        @NotNull(message = "La capacité est obligatoire")
        @Min(value = 1, message = "La capacité doit être au moins 1")
        Integer capacity,

        @NotNull(message = "L'emplacement est obligatoire")
        RestaurantTable.TableLocation location,

        Boolean available
) {}
