package com.tickethotel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Point d'entrée de l'application TicketHotel.
 *
 * Pour démarrer :
 *   1. Lancez d'abord PostgreSQL : docker-compose up -d
 *   2. Puis : mvn spring-boot:run
 *   3. Swagger : http://localhost:8080/swagger-ui.html
 */
@SpringBootApplication
public class TicketHotelApplication {
    public static void main(String[] args) {
        SpringApplication.run(TicketHotelApplication.class, args);
    }
}
