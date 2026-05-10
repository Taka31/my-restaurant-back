package com.restaurant.notification.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE         = "restaurant.exchange";
    public static final String RESERVATION_QUEUE = "reservation.created.queue";
    public static final String ROUTING_KEY      = "reservation.created";

    @Bean
    Queue reservationCreatedQueue() {
        return new Queue(RESERVATION_QUEUE, true);
    }

    @Bean
    TopicExchange exchange() {
        return new TopicExchange(EXCHANGE);
    }

    @Bean
    Binding binding(Queue reservationCreatedQueue, TopicExchange exchange) {
        return BindingBuilder.bind(reservationCreatedQueue).to(exchange).with(ROUTING_KEY);
    }

    @Bean
    MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}
