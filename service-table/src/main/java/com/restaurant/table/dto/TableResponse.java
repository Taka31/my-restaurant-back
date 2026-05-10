package com.restaurant.table.dto;

import com.restaurant.table.model.RestaurantTable;

public record TableResponse(
        Long id,
        Integer number,
        Integer capacity,
        RestaurantTable.TableLocation location,
        boolean available
) {
    public static TableResponse from(RestaurantTable table) {
        return new TableResponse(
                table.getId(),
                table.getNumber(),
                table.getCapacity(),
                table.getLocation(),
                table.isAvailable()
        );
    }
}
