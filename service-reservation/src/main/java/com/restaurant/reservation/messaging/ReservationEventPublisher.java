package com.restaurant.reservation.messaging;

import com.restaurant.reservation.config.RabbitMQConfig;
import com.restaurant.reservation.event.ReservationCreatedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.AmqpTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class ReservationEventPublisher {

    private final AmqpTemplate amqpTemplate;

    public void publishReservationCreated(ReservationCreatedEvent event) {
        amqpTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, event);
        log.info("Event publié : réservation {} pour {}", event.reservationId(), event.customerEmail());
    }
}
