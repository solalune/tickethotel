package com.tickethotel.controller;

import com.tickethotel.dto.request.LoginRequest;
import com.tickethotel.dto.request.RegisterClientRequest;
import com.tickethotel.dto.response.AuthResponse;
import com.tickethotel.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "Authentification", description = "Login et inscription client")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    @Operation(summary = "Connexion", description = "Retourne un token JWT valide 24h")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest req) {
        return ResponseEntity.ok(authService.login(req));
    }

    @PostMapping("/register/client")
    @Operation(summary = "Inscription client", description = "Crée un compte CLIENT pour un hôtel donné")
    public ResponseEntity<AuthResponse> registerClient(@Valid @RequestBody RegisterClientRequest req) {
        return ResponseEntity.status(201).body(authService.registerClient(req));
    }
}
