package com.tickethotel.controller;

import com.tickethotel.dto.request.*;
import com.tickethotel.dto.response.*;
import com.tickethotel.security.UserPrincipal;
import com.tickethotel.service.TicketService;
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
@RequestMapping("/tickets")
@RequiredArgsConstructor
@Tag(name = "Tickets", description = "Cycle de vie complet des tickets")
@SecurityRequirement(name = "bearerAuth")
public class TicketController {

    private final TicketService ticketService;

    @PostMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'TECHNICIAN', 'HOTEL_ADMIN')")
    @Operation(summary = "Créer un ticket")
    public ResponseEntity<TicketResponse> createTicket(
            @Valid @RequestBody CreateTicketRequest req,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.status(201).body(ticketService.createTicket(req, caller));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CLIENT', 'TECHNICIAN', 'HOTEL_ADMIN')")
    @Operation(summary = "Lister mes tickets (filtrés selon le rôle)")
    public ResponseEntity<List<TicketResponse>> getTickets(
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(ticketService.getTickets(caller));
    }

    @GetMapping("/{ticketId}")
    @PreAuthorize("hasAnyRole('CLIENT', 'TECHNICIAN', 'HOTEL_ADMIN')")
    @Operation(summary = "Détail d'un ticket avec ses commentaires")
    public ResponseEntity<TicketResponse> getTicket(
            @PathVariable Long ticketId,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(ticketService.getTicketById(ticketId, caller));
    }

    @PatchMapping("/{ticketId}/assign")
    @PreAuthorize("hasRole('HOTEL_ADMIN')")
    @Operation(summary = "Assigner un ticket à un technicien")
    public ResponseEntity<TicketResponse> assignTicket(
            @PathVariable Long ticketId,
            @Valid @RequestBody AssignTicketRequest req,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(ticketService.assignTicket(ticketId, req, caller));
    }

    @PatchMapping("/{ticketId}/status")
    @PreAuthorize("hasAnyRole('TECHNICIAN', 'HOTEL_ADMIN')")
    @Operation(summary = "Mettre à jour le statut d'un ticket")
    public ResponseEntity<TicketResponse> updateStatus(
            @PathVariable Long ticketId,
            @Valid @RequestBody UpdateTicketStatusRequest req,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.ok(ticketService.updateStatus(ticketId, req, caller));
    }

    @PostMapping("/{ticketId}/comments")
    @PreAuthorize("hasAnyRole('CLIENT', 'TECHNICIAN', 'HOTEL_ADMIN')")
    @Operation(summary = "Ajouter un commentaire à un ticket")
    public ResponseEntity<CommentResponse> addComment(
            @PathVariable Long ticketId,
            @Valid @RequestBody AddCommentRequest req,
            @AuthenticationPrincipal UserPrincipal caller) {
        return ResponseEntity.status(201).body(ticketService.addComment(ticketId, req, caller));
    }
}
