package com.restaurant.reservation.dto;

// Miroir du TableResponse de service-table, utilisé pour désérialiser les réponses Feign
public record TableDto(
        Long id,
        Integer number,
        Integer capacity,
        String location,
        boolean available
) {}
