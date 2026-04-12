package com.tickethotel.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class RootController {

    @GetMapping("/status")
    public Map<String, Object> status() {
        return Map.of(
                "message", "TicketHotel API backend is running",
                "status", "ok",
                "routes", Map.of(
                        "login", "/auth/login",
                        "register", "/auth/register/client",
                        "hotels", "/hotels"
                )
        );
    }
}
