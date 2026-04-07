package com.tickethotel.controller;

import com.tickethotel.dto.request.CreateHotelRequest;
import com.tickethotel.dto.response.HotelResponse;
import com.tickethotel.model.SubscriptionStatus;
import com.tickethotel.security.UserPrincipal;
import com.tickethotel.service.HotelService;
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
import java.util.Map;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
@Tag(name = "Hôtels", description = "Gestion des hôtels (SUPER_ADMIN)")
@SecurityRequirement(name = "bearerAuth")
public class HotelController {

    private final HotelService hotelService;

    @PostMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Créer un hôtel avec son abonnement")
    public ResponseEntity<HotelResponse> createHotel(@Valid @RequestBody CreateHotelRequest req) {
        return ResponseEntity.status(201).body(hotelService.createHotel(req));
    }

    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Lister tous les hôtels")
    public ResponseEntity<List<HotelResponse>> getAllHotels() {
        return ResponseEntity.ok(hotelService.getAllHotels());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN', 'HOTEL_ADMIN')")
    @Operation(summary = "Détail d'un hôtel")
    public ResponseEntity<HotelResponse> getHotel(@PathVariable Long id) {
        return ResponseEntity.ok(hotelService.getHotel(id));
    }

    // PATCH /hotels/subscriptions/{id}  → modifier abonnement (SUPER_ADMIN)
    @PatchMapping("/subscriptions/{subscriptionId}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Modifier un abonnement (changer de plan ou suspendre)")
    public ResponseEntity<HotelResponse> updateSubscription(
            @PathVariable Long subscriptionId,
            @RequestBody Map<String, Object> body) {

        Long planId = body.containsKey("planId") ? Long.valueOf(body.get("planId").toString()) : null;
        SubscriptionStatus status = body.containsKey("status")
                ? SubscriptionStatus.valueOf(body.get("status").toString()) : null;

        return ResponseEntity.ok(hotelService.updateSubscription(subscriptionId, planId, status));
    }
}
