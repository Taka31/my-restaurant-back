package com.restaurant.reservation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ServiceReservationApplication {

    public static void main(String[] args) {
        SpringApplication.run(ServiceReservationApplication.class, args);
    }
}
