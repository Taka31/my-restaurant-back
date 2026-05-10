package com.restaurant.notification.listener;

import com.restaurant.notification.config.RabbitMQConfig;
import com.restaurant.notification.event.ReservationCreatedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class ReservationEventListener {

    @RabbitListener(queues = RabbitMQConfig.RESERVATION_QUEUE)
    public void onReservationCreated(ReservationCreatedEvent event) {
        log.info("=== NOUVELLE RÉSERVATION ===");
        log.info("Client     : {} ({})", event.customerName(), event.customerEmail());
        log.info("Table      : {} | Convives : {}", event.tableNumber(), event.numberOfGuests());
        log.info("Date/Heure : {} de {} à {}", event.date(), event.startTime(), event.endTime());
        log.info("===========================");

        // Point d'extension : envoyer un vrai email via JavaMailSender ou un SMS
        sendConfirmationEmail(event);
    }

    private void sendConfirmationEmail(ReservationCreatedEvent event) {
        // TODO: intégrer JavaMailSender ou SendGrid
        log.info("Email de confirmation envoyé à {}", event.customerEmail());
    }
}
