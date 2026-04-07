package com.tickethotel.service;

import com.tickethotel.dto.request.CreateTicketRequest;
import com.tickethotel.dto.request.UpdateTicketStatusRequest;
import com.tickethotel.dto.response.TicketResponse;
import com.tickethotel.entity.*;
import com.tickethotel.exception.ApiException;
import com.tickethotel.mapper.EntityMapper;
import com.tickethotel.model.Role;
import com.tickethotel.model.TicketStatus;
import com.tickethotel.repository.*;
import com.tickethotel.security.UserPrincipal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock private TicketRepository ticketRepo;
    @Mock private UserRepository userRepo;
    @Mock private HotelRepository hotelRepo;
    @Mock private TicketCommentRepository commentRepo;
    @Mock private SubscriptionGuard subscriptionGuard;
    @Mock private EntityMapper mapper;

    @InjectMocks
    private TicketService ticketService;

    private Hotel hotel;
    private User clientUser;
    private User techUser;
    private User adminUser;
    private Ticket ticket;

    @BeforeEach
    void setUp() {
        hotel = Hotel.builder().id(1L).name("Hôtel Test").build();

        clientUser = User.builder().id(10L).email("client@test.com")
                .role(Role.CLIENT).hotel(hotel).active(true).build();

        techUser = User.builder().id(20L).email("tech@test.com")
                .role(Role.TECHNICIAN).hotel(hotel).active(true).build();

        adminUser = User.builder().id(30L).email("admin@test.com")
                .role(Role.HOTEL_ADMIN).hotel(hotel).active(true).build();

        ticket = Ticket.builder()
                .id(100L).title("Clim en panne").description("Chambre 204")
                .status(TicketStatus.OPEN).hotel(hotel).createdBy(clientUser)
                .build();
    }

    // ─── Création ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("Créer un ticket → statut OPEN, sauvegardé en BDD")
    void createTicket_success() {
        UserPrincipal caller = new UserPrincipal(10L, "client@test.com", Role.CLIENT, 1L);

        CreateTicketRequest req = new CreateTicketRequest();
        req.setTitle("Clim en panne");
        req.setDescription("Chambre 204");

        // Les mocks ne lèvent rien pour subscriptionGuard (comportement par défaut OK)
        when(hotelRepo.findById(1L)).thenReturn(Optional.of(hotel));
        when(userRepo.findById(10L)).thenReturn(Optional.of(clientUser));
        when(ticketRepo.save(any())).thenReturn(ticket);
        when(mapper.toTicketResponse(any())).thenReturn(
                TicketResponse.builder().id(100L).status(TicketStatus.OPEN).build()
        );

        TicketResponse response = ticketService.createTicket(req, caller);

        assertThat(response.getStatus()).isEqualTo(TicketStatus.OPEN);
        verify(ticketRepo, times(1)).save(any(Ticket.class));
        verify(subscriptionGuard, times(1)).checkCanCreateTicket(1L);
    }

    // ─── Lecture (filtrage par rôle) ──────────────────────────────────────────

    @Test
    @DisplayName("CLIENT voit uniquement ses propres tickets")
    void getTickets_asClient_onlyOwnTickets() {
        UserPrincipal caller = new UserPrincipal(10L, "client@test.com", Role.CLIENT, 1L);
        when(ticketRepo.findByHotelIdAndCreatedById(1L, 10L)).thenReturn(List.of(ticket));
        when(mapper.toTicketResponse(any())).thenReturn(TicketResponse.builder().build());

        ticketService.getTickets(caller);

        verify(ticketRepo).findByHotelIdAndCreatedById(1L, 10L);
        verify(ticketRepo, never()).findByHotelId(any());
    }

    @Test
    @DisplayName("TECHNICIAN voit uniquement les tickets qui lui sont assignés")
    void getTickets_asTechnician_onlyAssignedTickets() {
        UserPrincipal caller = new UserPrincipal(20L, "tech@test.com", Role.TECHNICIAN, 1L);
        when(ticketRepo.findByHotelIdAndAssignedToId(1L, 20L)).thenReturn(List.of());

        ticketService.getTickets(caller);

        verify(ticketRepo).findByHotelIdAndAssignedToId(1L, 20L);
        verify(ticketRepo, never()).findByHotelIdAndCreatedById(any(), any());
    }

    @Test
    @DisplayName("HOTEL_ADMIN voit tous les tickets de l'hôtel")
    void getTickets_asAdmin_allHotelTickets() {
        UserPrincipal caller = new UserPrincipal(30L, "admin@test.com", Role.HOTEL_ADMIN, 1L);
        when(ticketRepo.findByHotelId(1L)).thenReturn(List.of(ticket));
        when(mapper.toTicketResponse(any())).thenReturn(TicketResponse.builder().build());

        ticketService.getTickets(caller);

        verify(ticketRepo).findByHotelId(1L);
    }

    // ─── Isolation multi-tenant ───────────────────────────────────────────────

    @Test
    @DisplayName("Accès à un ticket d'un autre hôtel → ApiException 403")
    void getTicketById_wrongHotel_throwsForbidden() {
        // Le caller est dans l'hôtel 2, le ticket est dans l'hôtel 1
        UserPrincipal caller = new UserPrincipal(99L, "spy@autre.com", Role.HOTEL_ADMIN, 2L);
        when(ticketRepo.findById(100L)).thenReturn(Optional.of(ticket)); // ticket.hotel.id = 1

        assertThatThrownBy(() -> ticketService.getTicketById(100L, caller))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Accès refusé");
    }

    // ─── Changement de statut ─────────────────────────────────────────────────

    @Test
    @DisplayName("CLIENT ne peut pas changer le statut → ApiException 403")
    void updateStatus_asClient_throwsForbidden() {
        UserPrincipal caller = new UserPrincipal(10L, "client@test.com", Role.CLIENT, 1L);
        UpdateTicketStatusRequest req = new UpdateTicketStatusRequest();
        req.setStatus(TicketStatus.CLOSED);

        assertThatThrownBy(() -> ticketService.updateStatus(100L, req, caller))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("clients ne peuvent pas");
    }

    @Test
    @DisplayName("TECHNICIAN ne peut pas changer le statut d'un ticket non assigné → 403")
    void updateStatus_technicianNotAssigned_throwsForbidden() {
        // ticket.assignedTo = null → pas assigné à ce technicien
        UserPrincipal caller = new UserPrincipal(20L, "tech@test.com", Role.TECHNICIAN, 1L);
        UpdateTicketStatusRequest req = new UpdateTicketStatusRequest();
        req.setStatus(TicketStatus.IN_PROGRESS);

        when(ticketRepo.findById(100L)).thenReturn(Optional.of(ticket));

        assertThatThrownBy(() -> ticketService.updateStatus(100L, req, caller))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("tickets qui vous sont assignés");
    }

    @Test
    @DisplayName("Réouverture d'un ticket CLOSED → statut redevient OPEN")
    void updateStatus_reopenClosedTicket_becomesOpen() {
        ticket.setStatus(TicketStatus.CLOSED);
        UserPrincipal caller = new UserPrincipal(30L, "admin@test.com", Role.HOTEL_ADMIN, 1L);

        UpdateTicketStatusRequest req = new UpdateTicketStatusRequest();
        req.setStatus(TicketStatus.OPEN);

        when(ticketRepo.findById(100L)).thenReturn(Optional.of(ticket));
        when(ticketRepo.save(any())).thenReturn(ticket);
        when(mapper.toTicketResponse(any())).thenReturn(
                TicketResponse.builder().status(TicketStatus.OPEN).build()
        );

        TicketResponse response = ticketService.updateStatus(100L, req, caller);

        assertThat(response.getStatus()).isEqualTo(TicketStatus.OPEN);
    }
}
