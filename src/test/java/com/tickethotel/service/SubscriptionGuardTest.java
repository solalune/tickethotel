package com.tickethotel.service;

import com.tickethotel.entity.HotelSubscription;
import com.tickethotel.entity.SubscriptionPlan;
import com.tickethotel.exception.ApiException;
import com.tickethotel.model.Role;
import com.tickethotel.model.SubscriptionStatus;
import com.tickethotel.repository.HotelSubscriptionRepository;
import com.tickethotel.repository.TicketRepository;
import com.tickethotel.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests de SubscriptionGuard — la règle métier la plus critique du projet.
 * Chaque limite de plan est vérifiée ici.
 */
@ExtendWith(MockitoExtension.class)
class SubscriptionGuardTest {

    @Mock private HotelSubscriptionRepository subscriptionRepo;
    @Mock private UserRepository userRepo;
    @Mock private TicketRepository ticketRepo;

    @InjectMocks
    private SubscriptionGuard guard;

    private SubscriptionPlan basicPlan;
    private HotelSubscription activeSub;

    @BeforeEach
    void setUp() {
        basicPlan = SubscriptionPlan.builder()
                .id(1L).name("BASIC").price(49.0)
                .maxUsers(5).maxTechnicians(2).maxTicketsPerMonth(100)
                .advancedReporting(false)
                .build();

        activeSub = HotelSubscription.builder()
                .id(1L).plan(basicPlan)
                .status(SubscriptionStatus.ACTIVE)
                .startDate(LocalDate.now().minusDays(5))
                .endDate(LocalDate.now().plusDays(25))   // Valide encore 25 jours
                .build();
    }

    // ─── Vérification accès écriture ─────────────────────────────────────────

    @Test
    @DisplayName("Abonnement actif non expiré → accès écriture OK")
    void requireWriteAccess_activeSub_noException() {
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(activeSub));

        assertThatCode(() -> guard.requireWriteAccess(1L))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Aucun abonnement → exception 402 abonnement expiré")
    void requireWriteAccess_noSubscription_throwsExpired() {
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.empty());
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.SUSPENDED))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> guard.requireWriteAccess(1L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("expiré");
    }

    @Test
    @DisplayName("Abonnement suspendu → exception 403")
    void requireWriteAccess_suspendedSub_throwsSuspended() {
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.empty());
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.SUSPENDED))
                .thenReturn(Optional.of(activeSub));

        assertThatThrownBy(() -> guard.requireWriteAccess(1L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("suspendu");
    }

    // ─── Limites utilisateurs ─────────────────────────────────────────────────

    @Test
    @DisplayName("Plan BASIC : 4 users existants sur 5 max → ajout autorisé")
    void checkCanAddUser_belowLimit_noException() {
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(activeSub));
        when(userRepo.countByHotelIdAndActiveTrue(1L)).thenReturn(4L); // 4 sur 5

        assertThatCode(() -> guard.checkCanAddUser(1L)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Plan BASIC : 5 users sur 5 max → ajout refusé (403)")
    void checkCanAddUser_atLimit_throwsForbidden() {
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(activeSub));
        when(userRepo.countByHotelIdAndActiveTrue(1L)).thenReturn(5L); // LIMITE ATTEINTE

        assertThatThrownBy(() -> guard.checkCanAddUser(1L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Limite d'utilisateurs");
    }

    // ─── Limites techniciens ──────────────────────────────────────────────────

    @Test
    @DisplayName("Plan BASIC : 2 techniciens sur 2 max → ajout refusé (403)")
    void checkCanAddTechnician_atLimit_throwsForbidden() {
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(activeSub));
        when(userRepo.countByHotelIdAndRoleAndActiveTrue(1L, Role.TECHNICIAN))
                .thenReturn(2L); // LIMITE ATTEINTE

        assertThatThrownBy(() -> guard.checkCanAddTechnician(1L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Limite de techniciens");
    }

    // ─── Limites tickets mensuels ─────────────────────────────────────────────

    @Test
    @DisplayName("Plan BASIC : 100 tickets ce mois → création refusée (403)")
    void checkCanCreateTicket_atMonthlyLimit_throwsForbidden() {
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(activeSub));
        when(ticketRepo.countByHotelIdAndCreatedAtAfter(eq(1L), any(LocalDateTime.class)))
                .thenReturn(100L); // QUOTA MENSUEL ATTEINT

        assertThatThrownBy(() -> guard.checkCanCreateTicket(1L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("Limite de tickets mensuelle");
    }

    @Test
    @DisplayName("Plan ENTERPRISE (illimité) : tickets illimités (-1) → toujours autorisé")
    void checkCanCreateTicket_unlimitedPlan_alwaysAllowed() {
        SubscriptionPlan enterprisePlan = SubscriptionPlan.builder()
                .maxUsers(-1).maxTechnicians(-1).maxTicketsPerMonth(-1)  // -1 = illimité
                .advancedReporting(true)
                .build();
        activeSub.setPlan(enterprisePlan);

        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(activeSub));

        // Même avec 999999 tickets, ça ne doit pas lever d'exception
        assertThatCode(() -> guard.checkCanCreateTicket(1L)).doesNotThrowAnyException();
        // ticketRepo.count ne doit jamais être appelé pour un plan illimité
        verify(ticketRepo, never()).countByHotelIdAndCreatedAtAfter(any(), any());
    }

    @Test
    @DisplayName("Reporting avancé sur plan BASIC → ApiException 403")
    void checkAdvancedReporting_basicPlan_throwsForbidden() {
        when(subscriptionRepo.findByHotelIdAndStatus(1L, SubscriptionStatus.ACTIVE))
                .thenReturn(Optional.of(activeSub)); // basicPlan.advancedReporting = false

        assertThatThrownBy(() -> guard.checkAdvancedReporting(1L))
                .isInstanceOf(ApiException.class)
                .hasMessageContaining("ENTERPRISE");
    }
}
