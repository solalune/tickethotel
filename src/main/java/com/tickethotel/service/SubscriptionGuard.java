package com.tickethotel.service;

import com.tickethotel.entity.HotelSubscription;
import com.tickethotel.entity.SubscriptionPlan;
import com.tickethotel.exception.ApiException;
import com.tickethotel.model.Role;
import com.tickethotel.model.SubscriptionStatus;
import com.tickethotel.repository.HotelSubscriptionRepository;
import com.tickethotel.repository.TicketRepository;
import com.tickethotel.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * LE GARDIEN DES ABONNEMENTS — classe la plus importante du projet.
 *
 * Avant chaque opération d'écriture, on appelle cette classe pour vérifier :
 *   1. L'abonnement est-il actif ? (pas expiré, pas suspendu)
 *   2. La limite du plan est-elle respectée ? (users, techniciens, tickets)
 *
 * TOUTES les vérifications d'abonnement passent ici. Nulle part ailleurs.
 */
@Service
@RequiredArgsConstructor
public class SubscriptionGuard {

    private final HotelSubscriptionRepository subscriptionRepo;
    private final UserRepository userRepo;
    private final TicketRepository ticketRepo;

    /**
     * Récupère l'abonnement actif d'un hôtel.
     * Lève une exception si l'hôtel n'a pas d'abonnement actif.
     */
    public HotelSubscription getActiveSubscription(Long hotelId) {
        return subscriptionRepo.findByHotelIdAndStatus(hotelId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> ApiException.subscriptionExpired());
    }

    /**
     * Vérifie que l'abonnement permet les opérations d'écriture.
     * Appelé AVANT toute création/modification.
     */
    public HotelSubscription requireWriteAccess(Long hotelId) {
        // Cherche l'abonnement (actif ou expiré ou suspendu)
        HotelSubscription sub = subscriptionRepo
                .findByHotelIdAndStatus(hotelId, SubscriptionStatus.ACTIVE)
                .orElse(null);

        if (sub == null) {
            // Vérifie si c'est suspendu
            boolean suspended = subscriptionRepo
                    .findByHotelIdAndStatus(hotelId, SubscriptionStatus.SUSPENDED)
                    .isPresent();
            if (suspended) throw ApiException.subscriptionSuspended();
            throw ApiException.subscriptionExpired();
        }

        // Vérifie si la date de fin est dépassée
        if (sub.getEndDate().isBefore(LocalDate.now())) {
            sub.setStatus(SubscriptionStatus.EXPIRED);
            subscriptionRepo.save(sub);
            throw ApiException.subscriptionExpired();
        }

        return sub;
    }

    /**
     * Vérifie qu'on peut encore ajouter un utilisateur (limite du plan).
     */
    public void checkCanAddUser(Long hotelId) {
        HotelSubscription sub = requireWriteAccess(hotelId);
        SubscriptionPlan plan = sub.getPlan();

        if (plan.getMaxUsers() != -1) {  // -1 = illimité
            long current = userRepo.countByHotelIdAndActiveTrue(hotelId);
            if (current >= plan.getMaxUsers()) {
                throw ApiException.forbidden(
                    "Limite d'utilisateurs atteinte (" + plan.getMaxUsers() + "). Passez au plan supérieur."
                );
            }
        }
    }

    /**
     * Vérifie qu'on peut encore ajouter un technicien.
     */
    public void checkCanAddTechnician(Long hotelId) {
        HotelSubscription sub = requireWriteAccess(hotelId);
        SubscriptionPlan plan = sub.getPlan();

        if (plan.getMaxTechnicians() != -1) {
            long current = userRepo.countByHotelIdAndRoleAndActiveTrue(hotelId, Role.TECHNICIAN);
            if (current >= plan.getMaxTechnicians()) {
                throw ApiException.forbidden(
                    "Limite de techniciens atteinte (" + plan.getMaxTechnicians() + "). Passez au plan supérieur."
                );
            }
        }
    }

    /**
     * Vérifie qu'on peut encore créer un ticket ce mois-ci.
     */
    public void checkCanCreateTicket(Long hotelId) {
        HotelSubscription sub = requireWriteAccess(hotelId);
        SubscriptionPlan plan = sub.getPlan();

        if (plan.getMaxTicketsPerMonth() != -1) {
            // Début du mois courant
            LocalDateTime startOfMonth = LocalDateTime.now().withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
            long current = ticketRepo.countByHotelIdAndCreatedAtAfter(hotelId, startOfMonth);
            if (current >= plan.getMaxTicketsPerMonth()) {
                throw ApiException.forbidden(
                    "Limite de tickets mensuelle atteinte (" + plan.getMaxTicketsPerMonth() + "). Passez au plan supérieur."
                );
            }
        }
    }

    /**
     * Vérifie que le reporting avancé est disponible pour cet hôtel.
     */
    public void checkAdvancedReporting(Long hotelId) {
        HotelSubscription sub = getActiveSubscription(hotelId);
        if (!sub.getPlan().isAdvancedReporting()) {
            throw ApiException.forbidden("Le reporting avancé nécessite le plan ENTERPRISE.");
        }
    }
}
