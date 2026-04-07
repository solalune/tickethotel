package com.tickethotel.controller;

import com.tickethotel.dto.request.CreateUserRequest;
import com.tickethotel.dto.response.UserResponse;
import com.tickethotel.security.UserPrincipal;
import com.tickethotel.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hotels/{hotelId}/users")
@RequiredArgsConstructor
@Tag(name = "Utilisateurs", description = "Gestion des utilisateurs d'un hôtel (HOTEL_ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    @PostMapping
    @PreAuthorize("hasRole('HOTEL_ADMIN')")
    @Operation(summary = "Créer un utilisateur (technicien, client, ou admin)")
    public ResponseEntity<UserResponse> createUser(
            @PathVariable Long hotelId,
            @Valid @RequestBody CreateUserRequest req,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.status(201).body(userService.createUser(hotelId, req, caller));
    }

    @GetMapping
    @PreAuthorize("hasRole('HOTEL_ADMIN')")
    @Operation(summary = "Lister tous les utilisateurs de l'hôtel")
    public ResponseEntity<List<UserResponse>> getUsers(
            @PathVariable Long hotelId,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(userService.getHotelUsers(hotelId, caller));
    }

    @PatchMapping("/{userId}/toggle")
    @PreAuthorize("hasRole('HOTEL_ADMIN')")
    @Operation(summary = "Activer / Désactiver un utilisateur")
    public ResponseEntity<UserResponse> toggleUser(
            @PathVariable Long hotelId,
            @PathVariable Long userId,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(userService.toggleUserActive(hotelId, userId, caller));
    }
}
