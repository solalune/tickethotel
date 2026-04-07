package com.tickethotel.dto.response;

import lombok.*;
import java.util.Map;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class ReportResponse {
    private Long hotelId;
    private String hotelName;
    private long totalTickets;
    private long openTickets;
    private long inProgressTickets;
    private long resolvedTickets;
    private long closedTickets;
    private long ticketsThisMonth;
    private long totalUsers;
    private long totalTechnicians;
    // Clé = statut, Valeur = nombre (reporting avancé uniquement)
    private Map<String, Long> ticketsByStatus;
}
