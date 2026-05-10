package com.restaurant.gateway;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/fallback")
public class FallbackController {

    @GetMapping("/tables")
    public ResponseEntity<Map<String, Object>> tablesFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", 503,
                "message", "Le service des tables est temporairement indisponible. Veuillez réessayer dans quelques instants."
        ));
    }

    @GetMapping("/reservations")
    public ResponseEntity<Map<String, Object>> reservationsFallback() {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", 503,
                "message", "Le service des réservations est temporairement indisponible. Veuillez réessayer dans quelques instants."
        ));
    }
}
