package com.tickethotel.service;

import com.tickethotel.dto.request.*;
import com.tickethotel.dto.response.*;
import com.tickethotel.entity.*;
import com.tickethotel.exception.ApiException;
import com.tickethotel.mapper.EntityMapper;
import com.tickethotel.model.Role;
import com.tickethotel.model.TicketStatus;
import com.tickethotel.repository.*;
import com.tickethotel.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketRepository ticketRepo;
    private final UserRepository userRepo;
    private final HotelRepository hotelRepo;
    private final TicketCommentRepository commentRepo;
    private final SubscriptionGuard subscriptionGuard;
    private final EntityMapper mapper;

    /**
     * Crée un nouveau ticket.
     * Accessible à tous les rôles (client, technicien, admin).
     */
    @Transactional
    public TicketResponse createTicket(CreateTicketRequest req, UserPrincipal caller) {
        Long hotelId = caller.getHotelId();

        // ① Vérifie l'abonnement et le quota mensuel
        subscriptionGuard.checkCanCreateTicket(hotelId);

        Hotel hotel = hotelRepo.findById(hotelId)
                .orElseThrow(() -> ApiException.notFound("Hôtel introuvable"));

        User creator = userRepo.findById(caller.getId())
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));

        Ticket ticket = Ticket.builder()
                .title(req.getTitle())
                .description(req.getDescription())
                .status(TicketStatus.OPEN)
                .hotel(hotel)
                .createdBy(creator)
                .build();

        ticketRepo.save(ticket);
        return mapper.toTicketResponse(ticket);
    }

    /**
     * Retourne les tickets visibles par l'utilisateur connecté.
     * - CLIENT : seulement ses propres tickets
     * - TECHNICIAN : seulement les tickets qui lui sont assignés
     * - HOTEL_ADMIN : tous les tickets de l'hôtel
     */
    public List<TicketResponse> getTickets(UserPrincipal caller) {
        Long hotelId = caller.getHotelId();
        List<Ticket> tickets;

        switch (caller.getRole()) {
            case CLIENT:
                tickets = ticketRepo.findByHotelIdAndCreatedById(hotelId, caller.getId());
                break;
            case TECHNICIAN:
                tickets = ticketRepo.findByHotelIdAndAssignedToId(hotelId, caller.getId());
                break;
            default: // HOTEL_ADMIN ou SUPER_ADMIN
                tickets = ticketRepo.findByHotelId(hotelId);
        }

        return tickets.stream().map(mapper::toTicketResponse).collect(Collectors.toList());
    }

    /**
     * Retourne un ticket par son ID avec ses commentaires.
     */
    public TicketResponse getTicketById(Long ticketId, UserPrincipal caller) {
        Ticket ticket = findTicketWithAccess(ticketId, caller);

        // Charge les commentaires
        List<CommentResponse> comments = commentRepo
                .findByTicketIdOrderByCreatedAtAsc(ticketId)
                .stream()
                .map(mapper::toCommentResponse)
                .collect(Collectors.toList());

        TicketResponse response = mapper.toTicketResponse(ticket);
        response.setComments(comments);
        return response;
    }

    /**
     * Assigne un ticket à un technicien (HOTEL_ADMIN uniquement).
     */
    @Transactional
    public TicketResponse assignTicket(Long ticketId, AssignTicketRequest req, UserPrincipal caller) {
        // Seul l'admin peut assigner
        if (caller.getRole() != Role.HOTEL_ADMIN) {
            throw ApiException.forbidden("Seul un administrateur peut assigner des tickets.");
        }

        Ticket ticket = findTicketWithAccess(ticketId, caller);

        // Vérifie que le technicien appartient au même hôtel
        User technician = userRepo.findById(req.getTechnicianId())
                .orElseThrow(() -> ApiException.notFound("Technicien introuvable"));

        if (technician.getRole() != Role.TECHNICIAN) {
            throw ApiException.badRequest("L'utilisateur sélectionné n'est pas un technicien.");
        }

        if (!technician.getHotel().getId().equals(caller.getHotelId())) {
            throw ApiException.forbidden("Ce technicien n'appartient pas à votre hôtel.");
        }

        ticket.setAssignedTo(technician);
        ticket.setStatus(TicketStatus.ASSIGNED);
        ticketRepo.save(ticket);

        return mapper.toTicketResponse(ticket);
    }

    /**
     * Change le statut d'un ticket.
     * - TECHNICIAN : peut changer le statut des tickets qui lui sont assignés
     * - HOTEL_ADMIN : peut changer le statut de n'importe quel ticket
     * - CLIENT : ne peut pas changer le statut
     */
    @Transactional
    public TicketResponse updateStatus(Long ticketId, UpdateTicketStatusRequest req, UserPrincipal caller) {
        if (caller.getRole() == Role.CLIENT) {
            throw ApiException.forbidden("Les clients ne peuvent pas modifier le statut d'un ticket.");
        }

        Ticket ticket = findTicketWithAccess(ticketId, caller);

        // Si technicien, vérifie que c'est SON ticket
        if (caller.getRole() == Role.TECHNICIAN) {
            if (ticket.getAssignedTo() == null || !ticket.getAssignedTo().getId().equals(caller.getId())) {
                throw ApiException.forbidden("Vous ne pouvez modifier que les tickets qui vous sont assignés.");
            }
        }

        // Gère la logique de réouverture
        if (req.getStatus() == TicketStatus.OPEN && ticket.getStatus() == TicketStatus.CLOSED) {
            ticket.setStatus(TicketStatus.OPEN);
            ticket.setResolvedAt(null);
            ticketRepo.save(ticket);
            return mapper.toTicketResponse(ticket);
        }

        // Enregistre la date de résolution
        if (req.getStatus() == TicketStatus.RESOLVED) {
            ticket.setResolvedAt(LocalDateTime.now());
        }

        ticket.setStatus(req.getStatus());
        ticketRepo.save(ticket);
        return mapper.toTicketResponse(ticket);
    }

    /**
     * Ajoute un commentaire à un ticket.
     */
    @Transactional
    public CommentResponse addComment(Long ticketId, AddCommentRequest req, UserPrincipal caller) {
        Ticket ticket = findTicketWithAccess(ticketId, caller);

        User author = userRepo.findById(caller.getId())
                .orElseThrow(() -> ApiException.notFound("Utilisateur introuvable"));

        TicketComment comment = TicketComment.builder()
                .ticket(ticket)
                .author(author)
                .content(req.getContent())
                .build();

        commentRepo.save(comment);
        return mapper.toCommentResponse(comment);
    }

    // ─── Méthode privée utilitaire ───────────────────────────────────────────

    /**
     * Récupère un ticket en vérifiant que l'utilisateur y a accès (même hôtel).
     */
    private Ticket findTicketWithAccess(Long ticketId, UserPrincipal caller) {
        Ticket ticket = ticketRepo.findById(ticketId)
                .orElseThrow(() -> ApiException.notFound("Ticket introuvable (id=" + ticketId + ")"));

        // Vérifie que le ticket appartient à l'hôtel de l'utilisateur
        if (!ticket.getHotel().getId().equals(caller.getHotelId())) {
            throw ApiException.forbidden("Accès refusé à ce ticket.");
        }

        return ticket;
    }
}
