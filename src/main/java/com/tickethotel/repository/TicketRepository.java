package com.tickethotel.repository;

import com.tickethotel.entity.Ticket;
import com.tickethotel.model.TicketStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
    // Tous les tickets d'un hôtel
    List<Ticket> findByHotelId(Long hotelId);
    // Tickets d'un client spécifique
    List<Ticket> findByHotelIdAndCreatedById(Long hotelId, Long userId);
    // Tickets assignés à un technicien
    List<Ticket> findByHotelIdAndAssignedToId(Long hotelId, Long techId);
    // Compte les tickets créés ce mois (pour vérifier la limite du plan)
    long countByHotelIdAndCreatedAtAfter(Long hotelId, LocalDateTime since);
}
