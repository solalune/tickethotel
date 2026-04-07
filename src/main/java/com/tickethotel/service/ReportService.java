package com.tickethotel.service;

import com.tickethotel.dto.response.ReportResponse;
import com.tickethotel.entity.Hotel;
import com.tickethotel.exception.ApiException;
import com.tickethotel.model.Role;
import com.tickethotel.model.TicketStatus;
import com.tickethotel.repository.*;
import com.tickethotel.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final HotelRepository hotelRepo;
    private final TicketRepository ticketRepo;
    private final UserRepository userRepo;
    private final SubscriptionGuard subscriptionGuard;

    /**
     * Résumé des statistiques de l'hôtel.
     * Accessible à l'admin (plan PRO ou ENTERPRISE).
     */
    public ReportResponse getSummary(UserPrincipal caller) {
        if (caller.getRole() != Role.HOTEL_ADMIN) {
            throw ApiException.forbidden("Seul l'administrateur peut accéder aux rapports.");
        }

        Long hotelId = caller.getHotelId();
        // Vérifie que l'abonnement est actif (lecture exigée même pour les reports)
        subscriptionGuard.getActiveSubscription(hotelId);

        Hotel hotel = hotelRepo.findById(hotelId)
                .orElseThrow(() -> ApiException.notFound("Hôtel introuvable"));

        // Récupère les tickets et compte par statut
        var allTickets = ticketRepo.findByHotelId(hotelId);
        LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);

        long open        = allTickets.stream().filter(t -> t.getStatus() == TicketStatus.OPEN).count();
        long inProgress  = allTickets.stream().filter(t -> t.getStatus() == TicketStatus.IN_PROGRESS || t.getStatus() == TicketStatus.ASSIGNED).count();
        long resolved    = allTickets.stream().filter(t -> t.getStatus() == TicketStatus.RESOLVED).count();
        long closed      = allTickets.stream().filter(t -> t.getStatus() == TicketStatus.CLOSED).count();
        long thisMonth   = ticketRepo.countByHotelIdAndCreatedAtAfter(hotelId, startOfMonth);
        long totalUsers  = userRepo.countByHotelIdAndActiveTrue(hotelId);
        long totalTechs  = userRepo.countByHotelIdAndRoleAndActiveTrue(hotelId, com.tickethotel.model.Role.TECHNICIAN);

        return ReportResponse.builder()
                .hotelId(hotelId)
                .hotelName(hotel.getName())
                .totalTickets(allTickets.size())
                .openTickets(open)
                .inProgressTickets(inProgress)
                .resolvedTickets(resolved)
                .closedTickets(closed)
                .ticketsThisMonth(thisMonth)
                .totalUsers(totalUsers)
                .totalTechnicians(totalTechs)
                .build();
    }

    /**
     * Rapport détaillé avec répartition par statut (ENTERPRISE uniquement).
     */
    public ReportResponse getAdvancedReport(UserPrincipal caller) {
        if (caller.getRole() != Role.HOTEL_ADMIN) {
            throw ApiException.forbidden("Seul l'administrateur peut accéder aux rapports.");
        }

        // Vérifie que le plan ENTERPRISE est actif
        subscriptionGuard.checkAdvancedReporting(caller.getHotelId());

        ReportResponse base = getSummary(caller);

        // Ajoute la répartition détaillée par statut
        Map<String, Long> byStatus = new LinkedHashMap<>();
        byStatus.put("OPEN",        base.getOpenTickets());
        byStatus.put("IN_PROGRESS", base.getInProgressTickets());
        byStatus.put("RESOLVED",    base.getResolvedTickets());
        byStatus.put("CLOSED",      base.getClosedTickets());

        base.setTicketsByStatus(byStatus);
        return base;
    }
}
